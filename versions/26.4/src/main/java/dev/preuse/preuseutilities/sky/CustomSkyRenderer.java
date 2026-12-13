package dev.preuse.preuseutilities.sky;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;

public final class CustomSkyRenderer {
	private static final float ATLAS_W = 768.0F;
	private static final float ATLAS_H = 512.0F;
	private static final float FACE_SIZE = 256.0F;

	private static GpuBuffer vertexBuffer;
	// Looked up once instead of building the pipeline parameters every frame.
	private static RenderPipeline pipeline;
	private static TextureHandle preparedTexture;
	private static Identifier preparedTextureId;

	private CustomSkyRenderer() {
	}

	private static GpuBuffer getOrCreateBuffer() {
		if (vertexBuffer != null) {
			return vertexBuffer;
		}
		try (ByteBufferBuilder allocator = ByteBufferBuilder.exactlySized(24 * DefaultVertexFormat.POSITION_TEX_COLOR.getVertexSize())) {
			BufferBuilder builder = new BufferBuilder(allocator, PrimitiveTopology.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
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

				builder.addVertex(matrix, -100.0F, -100.0F, -100.0F).setUv(u0, v0).setColor(0xFFFFFFFF);
				builder.addVertex(matrix, -100.0F, -100.0F, 100.0F).setUv(u0, v1).setColor(0xFFFFFFFF);
				builder.addVertex(matrix, 100.0F, -100.0F, 100.0F).setUv(u1, v1).setColor(0xFFFFFFFF);
				builder.addVertex(matrix, 100.0F, -100.0F, -100.0F).setUv(u1, v0).setColor(0xFFFFFFFF);
			}
			try (MeshData mesh = builder.buildOrThrow()) {
				vertexBuffer = RenderSystem.getDevice().createBuffer(() -> "PreUse custom skybox", GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_COPY_DST, mesh.vertexBuffer());
			}
		}
		return vertexBuffer;
	}

	/**
	 * Loads the sky texture and creates the vertex buffer. Uploads are not allowed while a render pass is
	 * open, so this runs every client tick (outside rendering) instead of inside {@link #render}.
	 */
	public static void prepare(CustomSky sky) {
		if (sky == null || !sky.isCustom()) {
			return;
		}
		getOrCreateBuffer();
		Identifier id = sky.getTextureId();
		preparedTexture = Minecraft.getInstance().getTextureManager().getTexture(id);
		preparedTextureId = id;
	}

	/** Whether {@link #render} can draw this sky without uploading anything. */
	public static boolean isReady(CustomSky sky) {
		return sky != null && sky.isCustom() && vertexBuffer != null && preparedTexture != null
			&& sky.getTextureId().equals(preparedTextureId);
	}

	public static void render(CustomSky sky, RenderPass pass) {
		if (pass == null || !isReady(sky)) {
			return;
		}
		TextureHandle texture = preparedTexture;
		RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
		GpuBuffer indexBuffer = indices.getBuffer(36);
		GpuBufferSlice transforms = RenderSystem.getDynamicUniforms()
			.writeTransform(RenderSystem.getModelViewMatrixCopy());
		if (pipeline == null) {
			pipeline = RenderPipelines.sky(new RenderPipelines.SkyParameters(SkyRenderer.SkyElement.END_SKY));
		}

		pass.pushDebugGroup(() -> "PreUse custom sky");
		pass.setPipeline(RenderSystem.getCompiledPipeline(pipeline, pass.activeSubpass()));
		RenderSystem.bindDefaultUniforms(pass);
		pass.setUniform("DynamicTransforms", transforms);
		pass.setUniform("Sampler0", texture.textureView(), texture.sampler());
		pass.setVertexBuffer(0, vertexBuffer.slice());
		pass.setIndexBuffer(indexBuffer, indices.type());
		pass.drawIndexed(36, 1, 0, 0, 0);
		pass.popDebugGroup();
	}

	public static void close() {
		preparedTexture = null;
		preparedTextureId = null;
		if (vertexBuffer != null) {
			vertexBuffer.close();
			vertexBuffer = null;
		}
	}
}
