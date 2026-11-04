package com.moros.client.screen;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.moros.config.ModConfig;
import com.moros.enchanting.menu.TieredEnchantmentMenu;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.EnchantmentNames;
import net.minecraft.client.model.BookModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;

public class TieredEnchantmentScreen extends AbstractContainerScreen<TieredEnchantmentMenu> {
    private static final ResourceLocation[] ENABLED_LEVEL_SPRITES = new ResourceLocation[]{
        ResourceLocation.withDefaultNamespace("container/enchanting_table/level_1"),
        ResourceLocation.withDefaultNamespace("container/enchanting_table/level_2"),
        ResourceLocation.withDefaultNamespace("container/enchanting_table/level_3")
    };
    
    private static final ResourceLocation[] DISABLED_LEVEL_SPRITES = new ResourceLocation[]{
        ResourceLocation.withDefaultNamespace("container/enchanting_table/level_1_disabled"),
        ResourceLocation.withDefaultNamespace("container/enchanting_table/level_2_disabled"),
        ResourceLocation.withDefaultNamespace("container/enchanting_table/level_3_disabled")
    };
    
    private static final ResourceLocation ENCHANTMENT_SLOT_DISABLED_SPRITE = ResourceLocation.withDefaultNamespace("container/enchanting_table/enchantment_slot_disabled");
    private static final ResourceLocation ENCHANTMENT_SLOT_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("container/enchanting_table/enchantment_slot_highlighted");
    private static final ResourceLocation ENCHANTMENT_SLOT_SPRITE = ResourceLocation.withDefaultNamespace("container/enchanting_table/enchantment_slot");
    private static final ResourceLocation ENCHANTING_TABLE_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/container/enchanting_table.png");
    private static final ResourceLocation ENCHANTING_BOOK_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/enchanting_table_book.png");

    private final RandomSource random = RandomSource.create();
    private ItemStack last = ItemStack.EMPTY;
    private BookModel bookModel;
    
    public int time;
    public float flip;
    public float oFlip;
    public float flipT;
    public float flipA;
    public float open;
    public float oOpen;
    
    public TieredEnchantmentScreen(TieredEnchantmentMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        if (this.minecraft != null) {
            this.bookModel = new BookModel(this.minecraft.getEntityModels().bakeLayer(ModelLayers.BOOK));
        }
    }

    @Override
    public void containerTick() {
        super.containerTick();
        this.tickBook();
    }

    public void tickBook() {
        ItemStack current = this.menu.getSlot(TieredEnchantmentMenu.ITEM_SLOT).getItem();
        if (!ItemStack.matches(current, this.last)) {
            this.last = current;
            do {
                this.flipT += (float) (this.random.nextInt(4) - this.random.nextInt(4));
            } while (this.flip <= this.flipT + 1.0F && this.flip >= this.flipT - 1.0F);
        }

        this.time++;
        this.oFlip = this.flip;
        this.oOpen = this.open;
        
        boolean hasOptions = false;
        for (int i = 0; i < TieredEnchantmentMenu.OPTIONS_COUNT; i++) {
            if (this.menu.xpCosts[i] != 0) {
                hasOptions = true;
                break;
            }
        }

        this.open += hasOptions ? 0.2F : -0.2F;
        this.open = Mth.clamp(this.open, 0.0F, 1.0F);

        float diff = Mth.clamp((this.flipT - this.flip) * 0.4F, -0.2F, 0.2F);
        this.flipA += (diff - this.flipA) * 0.9F;
        this.flip += this.flipA;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int left = (this.width - this.imageWidth) / 2;
        int top = (this.height - this.imageHeight) / 2;

        if (this.isHovering(14, 14, 38, 31, mouseX, mouseY)) {
            if (this.minecraft != null && this.minecraft.player != null && this.minecraft.gameMode != null) {
                if (this.menu.clickMenuButton(this.minecraft.player, TieredEnchantmentMenu.REROLL_BUTTON_ID)) {
                    this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, TieredEnchantmentMenu.REROLL_BUTTON_ID);
                    return true;
                }
            }
        }

        for (int i = 0; i < 3; i++) {
            double dx = mouseX - (double)(left + 60);
            double dy = mouseY - (double)(top + 14 + 19 * i);
            if (dx >= 0.0 && dy >= 0.0 && dx < 108.0 && dy < 19.0) {
                if (this.minecraft != null && this.minecraft.gameMode != null && this.minecraft.player != null) {
                    if (this.menu.clickMenuButton(this.minecraft.player, i)) {
                        this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, i);
                        return true;
                    }
                }
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int left = (this.width - this.imageWidth) / 2;
        int top = (this.height - this.imageHeight) / 2;
        guiGraphics.blit(ENCHANTING_TABLE_LOCATION, left, top, 0, 0, this.imageWidth, this.imageHeight);
        this.renderBook(guiGraphics, left, top, partialTick);

        if (this.menu.isSpecialItem()) {
            renderSpecialOption(guiGraphics, left, top, mouseX, mouseY);
        } 
        else {
            renderStandardOptions(guiGraphics, left, top, mouseX, mouseY);
        }
    }

    private void renderBook(GuiGraphics guiGraphics, int x, int y, float partialTick) {
        float openProgress = Mth.lerp(partialTick, this.oOpen, this.open);
        float flipProgress = Mth.lerp(partialTick, this.oFlip, this.flip);
        Lighting.setupForEntityInInventory();
        PoseStack poseStack = guiGraphics.pose();
        poseStack.pushPose();
        poseStack.translate((float) x + 33.0F, (float) y + 31.0F, 100.0F);
        poseStack.scale(-40.0F, 40.0F, 40.0F);
        poseStack.mulPose(Axis.XP.rotationDegrees(25.0F));
        poseStack.translate((1.0F - openProgress) * 0.2F, (1.0F - openProgress) * 0.1F, (1.0F - openProgress) * 0.25F);
        float yaw = -(1.0F - openProgress) * 90.0F - 90.0F;
        poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
        float pageA = Mth.clamp(Mth.frac(flipProgress + 0.25F) * 1.6F - 0.3F, 0.0F, 1.0F);
        float pageB = Mth.clamp(Mth.frac(flipProgress + 0.75F) * 1.6F - 0.3F, 0.0F, 1.0F);
        this.bookModel.setupAnim(0.0F, pageA, pageB, openProgress);
        VertexConsumer buffer = guiGraphics.bufferSource().getBuffer(this.bookModel.renderType(ENCHANTING_BOOK_LOCATION));
        this.bookModel.renderToBuffer(poseStack, buffer, 15728880, OverlayTexture.NO_OVERLAY);
        guiGraphics.flush();
        poseStack.popPose();
        Lighting.setupFor3DItems();
    }

    private void renderSpecialOption(GuiGraphics guiGraphics, int left, int top, int mouseX, int mouseY) {
        int slotX = left + 60;
        int slotY = top + 14;
        int cost = this.menu.xpCosts[0];
        int lapis = this.menu.getGoldCount();
        boolean creative = this.minecraft != null && this.minecraft.player != null && this.minecraft.player.getAbilities().instabuild;
        int playerXp = this.minecraft != null && this.minecraft.player != null ? this.minecraft.player.totalExperience : 0;
        int reqLapis = ModConfig.get().enchanting.goldenApple.lapisCost;
        boolean canAfford = creative || (lapis >= reqLapis && playerXp >= cost);

        RenderSystem.enableBlend();
        if (!canAfford) {
            guiGraphics.blitSprite(ENCHANTMENT_SLOT_DISABLED_SPRITE, slotX, slotY, 108, 19);
            guiGraphics.blitSprite(DISABLED_LEVEL_SPRITES[0], slotX + 1, slotY + 1, 16, 16);
            RenderSystem.disableBlend();
            guiGraphics.drawWordWrap(this.font, Items.ENCHANTED_GOLDEN_APPLE.getDescription(), slotX + 20, slotY + 2, 66, (6839882 & 16711422) >> 1);
            String costStr = String.valueOf(cost);
            guiGraphics.drawString(this.font, costStr, slotX + 106 - this.font.width(costStr), slotY + 8, 4226832);
        } 
        else {
            boolean hovered = mouseX >= slotX && mouseY >= slotY && mouseX < slotX + 108 && mouseY < slotY + 19;
            ResourceLocation slotSprite = hovered ? ENCHANTMENT_SLOT_HIGHLIGHTED_SPRITE : ENCHANTMENT_SLOT_SPRITE;
            guiGraphics.blitSprite(slotSprite, slotX, slotY, 108, 19);
            guiGraphics.blitSprite(ENABLED_LEVEL_SPRITES[0], slotX + 1, slotY + 1, 16, 16);
            RenderSystem.disableBlend();
            int textColor = hovered ? 16777088 : 16766720;
            int costColor = hovered ? 16777088 : 8453920;
            guiGraphics.drawWordWrap(this.font, Items.ENCHANTED_GOLDEN_APPLE.getDescription(), slotX + 20, slotY + 2, 66, textColor);
            String costStr = String.valueOf(cost);
            guiGraphics.drawString(this.font, costStr, slotX + 106 - this.font.width(costStr), slotY + 8, costColor);
        }

        RenderSystem.enableBlend();
        guiGraphics.blitSprite(ENCHANTMENT_SLOT_DISABLED_SPRITE, left + 60, top + 14 + 19, 108, 19);
        guiGraphics.blitSprite(ENCHANTMENT_SLOT_DISABLED_SPRITE, left + 60, top + 14 + 38, 108, 19);
        RenderSystem.disableBlend();
    }

    private void renderStandardOptions(GuiGraphics guiGraphics, int left, int top, int mouseX, int mouseY) {
        EnchantmentNames.getInstance().initSeed(this.menu.getEnchantmentSeed());
        int lapis = this.menu.getGoldCount();
        boolean creative = this.minecraft != null && this.minecraft.player != null && this.minecraft.player.getAbilities().instabuild;
        int playerXp = this.minecraft != null && this.minecraft.player != null ? this.minecraft.player.totalExperience : 0;

        for (int i = 0; i < TieredEnchantmentMenu.OPTIONS_COUNT; i++) {
            int slotX = left + 60;
            int slotY = top + 14 + 19 * i;
            int cost = this.menu.xpCosts[i];
            if (cost == 0) {
                RenderSystem.enableBlend();
                guiGraphics.blitSprite(ENCHANTMENT_SLOT_DISABLED_SPRITE, slotX, slotY, 108, 19);
                RenderSystem.disableBlend();
                continue;
            }

            String costStr = String.valueOf(cost);
            int textWidth = 86 - this.font.width(costStr);
            FormattedText runeName = EnchantmentNames.getInstance().getRandomName(this.font, textWidth);
            boolean canAfford = creative || (lapis >= (i + 1) && playerXp >= cost);

            RenderSystem.enableBlend();
            if (!canAfford) {
                guiGraphics.blitSprite(ENCHANTMENT_SLOT_DISABLED_SPRITE, slotX, slotY, 108, 19);
                guiGraphics.blitSprite(DISABLED_LEVEL_SPRITES[i], slotX + 1, slotY + 1, 16, 16);
                RenderSystem.disableBlend();
                guiGraphics.drawWordWrap(this.font, runeName, slotX + 20, slotY + 2, textWidth, (6839882 & 16711422) >> 1);
                guiGraphics.drawString(this.font, costStr, slotX + 106 - this.font.width(costStr), slotY + 8, 4226832);
            } 
            else {
                boolean hovered = mouseX >= slotX && mouseY >= slotY && mouseX < slotX + 108 && mouseY < slotY + 19;
                ResourceLocation slotSprite = hovered ? ENCHANTMENT_SLOT_HIGHLIGHTED_SPRITE : ENCHANTMENT_SLOT_SPRITE;
                guiGraphics.blitSprite(slotSprite, slotX, slotY, 108, 19);
                guiGraphics.blitSprite(ENABLED_LEVEL_SPRITES[i], slotX + 1, slotY + 1, 16, 16);
                RenderSystem.disableBlend();
                int runeColor = hovered ? 16777088 : 6839882;
                int costColor = hovered ? 16777088 : 8453920;
                guiGraphics.drawWordWrap(this.font, runeName, slotX + 20, slotY + 2, textWidth, runeColor);
                guiGraphics.drawString(this.font, costStr, slotX + 106 - this.font.width(costStr), slotY + 8, costColor);
            }
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        this.renderTooltip(guiGraphics, mouseX, mouseY);

        if (this.isHovering(14, 14, 38, 31, mouseX, mouseY)) {
            renderBookTooltip(guiGraphics, mouseX, mouseY);
            return;
        }

        if (this.menu.isSpecialItem()) {
            renderSpecialTooltip(guiGraphics, mouseX, mouseY);
        } 
        else {
            renderStandardTooltip(guiGraphics, mouseX, mouseY);
        }
    }

    private void appendCosts(List<Component> list, int xpCost, int lapisCost, boolean creative) {
        if (creative) {
            return;
        }
        list.add(CommonComponents.EMPTY);
        int currentXp = this.minecraft != null && this.minecraft.player != null ? this.minecraft.player.totalExperience : 0;
        int currentLapis = this.menu.getGoldCount();

        ChatFormatting xpColor = currentXp >= xpCost ? ChatFormatting.GRAY : ChatFormatting.RED;
        list.add(Component.translatable("container.enchant.cost.xp", xpCost).withStyle(xpColor));

        ChatFormatting lapisColor = currentLapis >= lapisCost ? ChatFormatting.GRAY : ChatFormatting.RED;
        Component lapisText = lapisCost == 1
            ? Component.translatable("container.enchant.lapis.one")
            : Component.translatable("container.enchant.lapis.many", lapisCost);
        list.add(lapisText.copy().withStyle(lapisColor));
    }

    private void renderBookTooltip(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        List<Component> list = new ArrayList<>();
        list.add(Component.translatable("container.enchant.reroll.title").withStyle(ChatFormatting.GOLD));

        boolean creative = this.minecraft != null && this.minecraft.player != null && this.minecraft.player.getAbilities().instabuild;
        int reqXp = ModConfig.get().enchanting.reroll.experienceCost;
        int reqLapis = ModConfig.get().enchanting.reroll.lapisCost;
        appendCosts(list, reqXp, reqLapis, creative);
        guiGraphics.renderComponentTooltip(this.font, list, mouseX, mouseY);
    }

    private void renderSpecialTooltip(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int cost = this.menu.xpCosts[0];
        if (cost <= 0 || !this.isHovering(60, 14, 108, 17, mouseX, mouseY)) {
            return;
        }

        List<Component> list = new ArrayList<>();
        list.add(Items.ENCHANTED_GOLDEN_APPLE.getDescription().copy().withStyle(ChatFormatting.YELLOW));

        boolean creative = this.minecraft != null && this.minecraft.player != null && this.minecraft.player.getAbilities().instabuild;
        int reqLapis = ModConfig.get().enchanting.goldenApple.lapisCost;
        appendCosts(list, cost, reqLapis, creative);
        guiGraphics.renderComponentTooltip(this.font, list, mouseX, mouseY);
    }

    private void renderStandardTooltip(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (this.minecraft == null || this.minecraft.level == null) {
            return;
        }

        boolean creative = this.minecraft.player != null && this.minecraft.player.getAbilities().instabuild;
        Registry<Enchantment> registry = this.minecraft.level.registryAccess().registryOrThrow(Registries.ENCHANTMENT);

        for (int i = 0; i < TieredEnchantmentMenu.OPTIONS_COUNT; i++) {
            int cost = this.menu.xpCosts[i];
            int clueId = this.menu.enchantClue[i];
            int clueLevel = this.menu.levelClue[i];
            Optional<Holder.Reference<Enchantment>> holder = registry.getHolder(clueId);

            if (holder.isEmpty() || cost <= 0 || clueLevel < 0) {
                continue;
            }

            if (this.isHovering(60, 14 + 19 * i, 108, 17, mouseX, mouseY)) {
                List<Component> list = new ArrayList<>();
                list.add(Component.translatable("container.enchant.clue", Enchantment.getFullname(holder.get(), clueLevel)).withStyle(ChatFormatting.WHITE));
                appendCosts(list, cost, i + 1, creative);
                guiGraphics.renderComponentTooltip(this.font, list, mouseX, mouseY);
                break;
            }
        }
    }
}
