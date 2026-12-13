package dev.preuse.preuseutilities.sky;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.util.BufferAllocator;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.OptionalDouble;
import java.util.OptionalInt;

public final class CustomSkyRenderer {
	private static final float ATLAS_W = 768.0F;
	private static final float ATLAS_H = 512.0F;
	private static final float FACE_SIZE = 256.0F;

	// Constant uniform inputs, shared instead of allocated every frame.
	private static final Vector4f WHITE = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
	private static final Vector3f NO_OFFSET = new Vector3f();
	private static final Matrix4f IDENTITY = new Matrix4f();

	private static GpuBuffer vertexBuffer;

	private CustomSkyRenderer() {
	}

	private static GpuBuffer getOrCreateBuffer() {
		if (vertexBuffer != null) {
			return vertexBuffer;
		}
		try (BufferAllocator allocator = BufferAllocator.fixedSized(24 * VertexFormats.POSITION_TEXTURE_COLOR.getVertexSize())) {
			BufferBuilder builder = new BufferBuilder(allocator, VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
			for (int i = 0; i < 6; i++) {
				Matrix4f matrix = new Matrix4f();
				switch (i) {
					case 1 -> matrix.rotationX((float) (Math.PI / 2));
					case 2 -> matrix.rotationX((float) (-Math.PI / 2));
					case 3 -> matrix.rotationX((float) Math.PI);
					case 4 -> matrix.rotationZ((float) (Math.PI / 2));
					case 5 -> matrix.rotationZ((float) (-Math.PI / 2));
					default -> { }
				}
				int col = i % 3;
				int row = i / 3;
				float u0 = (col * FACE_SIZE + 0.5F) / ATLAS_W;
				float u1 = ((col + 1) * FACE_SIZE - 0.5F) / ATLAS_W;
				float v0 = (row * FACE_SIZE + 0.5F) / ATLAS_H;
				float v1 = ((row + 1) * FACE_SIZE - 0.5F) / ATLAS_H;

				builder.vertex(matrix, -100.0F, -100.0F, -100.0F).texture(u0, v0).color(0xFFFFFFFF);
				builder.vertex(matrix, -100.0F, -100.0F, 100.0F).texture(u0, v1).color(0xFFFFFFFF);
				builder.vertex(matrix, 100.0F, -100.0F, 100.0F).texture(u1, v1).color(0xFFFFFFFF);
				builder.vertex(matrix, 100.0F, -100.0F, -100.0F).texture(u1, v0).color(0xFFFFFFFF);
			}
			try (BuiltBuffer built = builder.end()) {
				vertexBuffer = RenderSystem.getDevice().createBuffer(() -> "PreUse custom skybox", GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_COPY_DST, built.getBuffer());
			}
		}
		return vertexBuffer;
	}

	public static void render(CustomSky sky) {
		if (sky == null || !sky.isCustom()) {
			return;
		}
		MinecraftClient client = MinecraftClient.getInstance();
		AbstractTexture texture = client.getTextureManager().getTexture(sky.getTextureId());
		RenderSystem.ShapeIndexBuffer shapeIndexBuffer = RenderSystem.getSequentialBuffer(VertexFormat.DrawMode.QUADS);
		GpuBuffer indexBuffer = shapeIndexBuffer.getIndexBuffer(36);
		GpuTextureView colorView = client.getFramebuffer().getColorAttachmentView();
		GpuTextureView depthView = client.getFramebuffer().getDepthAttachmentView();
		GpuBufferSlice transforms = RenderSystem.getDynamicUniforms()
			.write(RenderSystem.getModelViewMatrix(), WHITE, NO_OFFSET, IDENTITY);

		try (RenderPass pass = RenderSystem.getDevice()
				.createCommandEncoder()
				.createRenderPass(() -> "PreUse custom sky", colorView, OptionalInt.empty(), depthView, OptionalDouble.empty())) {
			pass.setPipeline(RenderPipelines.POSITION_TEX_COLOR_END_SKY);
			RenderSystem.bindDefaultUniforms(pass);
			pass.setUniform("DynamicTransforms", transforms);
			pass.bindTexture("Sampler0", texture.getGlTextureView(), texture.getSampler());
			pass.setVertexBuffer(0, getOrCreateBuffer());
			pass.setIndexBuffer(indexBuffer, shapeIndexBuffer.getIndexType());
			pass.drawIndexed(0, 0, 36, 1);
		}
	}

	public static void close() {
		if (vertexBuffer != null) {
			vertexBuffer.close();
			vertexBuffer = null;
		}
	}
}
