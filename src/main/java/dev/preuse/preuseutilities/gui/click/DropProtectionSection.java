package dev.preuse.preuseutilities.gui.click;

import dev.preuse.preuseutilities.config.PreUseConfig;
import dev.preuse.preuseutilities.gui.render.UiRender;
import dev.preuse.preuseutilities.gui.theme.GuiTheme;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.Item;
import net.minecraft.text.Text;

public class DropProtectionSection extends ItemListSection {
	private static final int PILL_W = 60;
	private static final int PILL_H = 14;

	public DropProtectionSection(boolean initialExpanded) {
		super(
			"drop_tweaks",
			Text.translatable("gui.preuseutilities.section.drop_tweaks"),
			initialExpanded,
			PreUseConfig.get().isDropProtectionEnabled()
		);
	}

	@Override
	protected boolean isMasterEnabled() {
		return PreUseConfig.get().isDropProtectionEnabled();
	}

	@Override
	protected void toggleMasterEnabled() {
		PreUseConfig config = PreUseConfig.get();
		config.setDropProtectionEnabled(!config.isDropProtectionEnabled());
		config.save();
	}

	@Override
	protected boolean isItemSelected(Item item) {
		return PreUseConfig.get().isBlocked(item);
	}

	@Override
	protected int getRightControlReservedWidth() {
		return PILL_W + 10;
	}

	@Override
	protected void renderRowControls(
		DrawContext ctx,
		TextRenderer tr,
		ItemEntry entry,
		int rowX,
		int rowY,
		int rowW,
		int mouseX,
		int mouseY,
		GuiTheme theme,
		float dt
	) {
		boolean blocked = PreUseConfig.get().isBlocked(entry.item());
		int pillX = rowX + rowW - PILL_W - 6;
		int pillY = rowY + 3;
		boolean hovered = mouseX >= pillX && mouseX < pillX + PILL_W && mouseY >= pillY && mouseY < pillY + PILL_H;
		float h = this.hover.update("pill:" + entry.lowerId(), hovered, dt);

		if (blocked) {
			int fill = UiRender.lerpColor(0xFFB0283A, 0xFFD0384C, h);
			UiRender.roundRect(ctx, pillX, pillY, PILL_W, PILL_H, fill);
		} else {
			UiRender.roundRect(ctx, pillX, pillY, PILL_W, PILL_H, UiRender.lerpColor(0x28000000, UiRender.withAlpha(theme.accent, 0x25), h));
			UiRender.outline(ctx, pillX, pillY, PILL_W, PILL_H, UiRender.withAlpha(theme.textDim, 0x80));
		}

		Text label = Text.translatable(blocked ? "gui.preuseutilities.blocked_pill" : "gui.preuseutilities.allowed_pill");
		int textW = tr.getWidth(label);
		int textColor = blocked ? 0xFFFFFFFF : theme.textDim;
		ctx.drawText(tr, label, pillX + (PILL_W - textW) / 2, pillY + 3, textColor, blocked);
	}

	@Override
	protected boolean handleRowClick(ItemEntry entry, int rowX, int rowY, int rowW, double mx, double my, int button) {
		if (button != 0) {
			return false;
		}
		int pillX = rowX + rowW - PILL_W - 6;
		if (mx >= pillX && mx <= pillX + PILL_W) {
			PreUseConfig config = PreUseConfig.get();
			config.setBlocked(entry.item(), !config.isBlocked(entry.item()));
			config.save();
			if (this.showSelectedOnly) {
				recomputeFilter();
			}
			return true;
		}
		return false;
	}
}
