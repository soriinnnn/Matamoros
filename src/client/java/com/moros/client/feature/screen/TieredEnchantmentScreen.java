package com.moros.client.feature.screen;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.moros.config.ModConfig;
import com.moros.feature.workstation.enchanting.menu.TieredEnchantmentMenu;
import com.moros.feature.workstation.enchanting.tier.EnchantingTier;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.EnchantmentNames;
import net.minecraft.client.model.BookModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;

public class TieredEnchantmentScreen extends AbstractContainerScreen<TieredEnchantmentMenu> {
    private static final int REROLL_X = 17;
    private static final int REROLL_Y = 19;
    private static final int REROLL_W = 32;
    private static final int REROLL_H = 22;
    
    private static final int OPTION_X = 60;
    private static final int OPTION_Y = 14;
    private static final int OPTION_W = 108;
    private static final int OPTION_H = 19;
    private static final int OPTION_TEXT_WIDTH = 96;
    
    private static final float BOOK_X = 33.0F;
    private static final float BOOK_Y = 31.0F;
    private static final float BOOK_SCALE = 40.0F;
    
    private static final int RUNE_COLOR = 0x685E4A;
    private static final int HOVER_COLOR = 0xFFFF80;
    private static final int COST_COLOR = 0x80FF20;
    private static final int DISABLED_NAME_COLOR = 0x342F25;
    private static final int DISABLED_COST_COLOR = 0x407F10;

    private static final ResourceLocation ENCHANTMENT_SLOT_DISABLED_SPRITE = ResourceLocation.withDefaultNamespace("container/enchanting_table/enchantment_slot_disabled");
    private static final ResourceLocation ENCHANTMENT_SLOT_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("container/enchanting_table/enchantment_slot_highlighted");
    private static final ResourceLocation ENCHANTMENT_SLOT_SPRITE = ResourceLocation.withDefaultNamespace("container/enchanting_table/enchantment_slot");
    private static final ResourceLocation DIAMOND_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/container/enchanting_table.png");
    private static final ResourceLocation EMERALD_LOCATION = ResourceLocation.fromNamespaceAndPath("matamoros", "textures/gui/container/emerald_enchanting_table.png");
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

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.minecraft == null || this.minecraft.player == null || this.minecraft.gameMode == null) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        if (this.menu.canReroll() && this.isHovering(REROLL_X, REROLL_Y, REROLL_W, REROLL_H, mouseX, mouseY) && this.menu.clickMenuButton(this.minecraft.player, TieredEnchantmentMenu.REROLL_BUTTON_ID)) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, TieredEnchantmentMenu.REROLL_BUTTON_ID);
            this.flipPage();
            return true;
        }
        for (int i = 0; i < TieredEnchantmentMenu.OPTIONS_COUNT; i++) {
            if (this.isHovering(OPTION_X, OPTION_Y + OPTION_H * i, OPTION_W, OPTION_H, mouseX, mouseY) && this.menu.clickMenuButton(this.minecraft.player, i)) {
                this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, i);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        ResourceLocation texture = this.menu.getTier() == EnchantingTier.EMERALD ? EMERALD_LOCATION : DIAMOND_LOCATION;
        graphics.blit(texture, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
        this.renderBook(graphics, this.leftPos, this.topPos, partialTick);

        if (this.menu.isSpecialItem()) {
            renderSpecialOptions(graphics, mouseX, mouseY);
            return;
        }
        renderStandardOptions(graphics, mouseX, mouseY);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        if (this.menu.canReroll() && this.isHovering(REROLL_X, REROLL_Y, REROLL_W, REROLL_H, mouseX, mouseY)) {
            renderRerollTooltip(graphics, mouseX, mouseY);
        }
        else if (this.menu.isSpecialItem()) {
            renderSpecialTooltip(graphics, mouseX, mouseY);
        }
        else {
            renderStandardTooltip(graphics, mouseX, mouseY);
        }
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    public void tickBook() {
        ItemStack current = this.menu.getSlot(TieredEnchantmentMenu.ITEM_SLOT).getItem();
        if (!ItemStack.matches(current, this.last)) {
            this.last = current;
            this.flipPage();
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

    private void flipPage() {
        do {
            this.flipT += (float) (this.random.nextInt(4) - this.random.nextInt(4));
        } 
        while (this.flip <= this.flipT + 1.0F && this.flip >= this.flipT - 1.0F);
    }

    private void renderBook(GuiGraphics graphics, int x, int y, float partialTick) {
        float openProgress = Mth.lerp(partialTick, this.oOpen, this.open);
        float flipProgress = Mth.lerp(partialTick, this.oFlip, this.flip);
        float pageA = Mth.clamp(Mth.frac(flipProgress + 0.25F) * 1.6F - 0.3F, 0.0F, 1.0F);
        float pageB = Mth.clamp(Mth.frac(flipProgress + 0.75F) * 1.6F - 0.3F, 0.0F, 1.0F);
        float yaw = -(1.0F - openProgress) * 90.0F - 90.0F;

        Lighting.setupForEntityInInventory();

        PoseStack poseStack = graphics.pose();
        poseStack.pushPose();
        poseStack.translate(x + BOOK_X, y + BOOK_Y, 100.0F);
        poseStack.scale(-BOOK_SCALE, BOOK_SCALE, BOOK_SCALE);
        poseStack.mulPose(Axis.XP.rotationDegrees(25.0F));
        poseStack.translate((1.0F - openProgress) * 0.2F, (1.0F - openProgress) * 0.1F, (1.0F - openProgress) * 0.25F);
        poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));

        this.bookModel.setupAnim(0.0F, pageA, pageB, openProgress);
        VertexConsumer buffer = graphics.bufferSource().getBuffer(this.bookModel.renderType(ENCHANTING_BOOK_LOCATION));
        this.bookModel.renderToBuffer(poseStack, buffer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        graphics.flush();
        poseStack.popPose();

        Lighting.setupFor3DItems();
    }

    private void drawOptionSlot(GuiGraphics graphics, int x, int y, boolean affordable, boolean hovered) {
        ResourceLocation slot = !affordable ? ENCHANTMENT_SLOT_DISABLED_SPRITE : (hovered ? ENCHANTMENT_SLOT_HIGHLIGHTED_SPRITE : ENCHANTMENT_SLOT_SPRITE);

        RenderSystem.enableBlend();
        graphics.blitSprite(slot, x, y, OPTION_W, OPTION_H);
        RenderSystem.disableBlend();
    }

    private void drawOptionText(GuiGraphics graphics, FormattedText text, int textWidth, int xpCost, int x, int y, boolean affordable, boolean hovered) {
        int textColor = !affordable ? DISABLED_NAME_COLOR : (hovered ? HOVER_COLOR : RUNE_COLOR);
        int costColor = !affordable ? DISABLED_COST_COLOR : (hovered ? HOVER_COLOR : COST_COLOR);

        String cost = String.valueOf(xpCost);
        graphics.drawWordWrap(this.font, text, x + 5, y + 2, textWidth, textColor);
        graphics.drawString(this.font, cost, x + OPTION_W - 2 - this.font.width(cost), y + 8, costColor);
    }

    private void drawDisabledSlots(GuiGraphics graphics, int from, int to) {
        RenderSystem.enableBlend();
        for (int i = from; i < to; i++) {
            graphics.blitSprite(ENCHANTMENT_SLOT_DISABLED_SPRITE, this.leftPos + OPTION_X, this.topPos + OPTION_Y + OPTION_H * i, OPTION_W, OPTION_H);
        }
        RenderSystem.disableBlend();
    }

    private void renderStandardOptions(GuiGraphics graphics, int mouseX, int mouseY) {
        if (this.minecraft == null || this.minecraft.player == null) {
            return;
        }
        EnchantmentNames.getInstance().initSeed(this.menu.getEnchantmentSeed());

        for (int i = 0; i < TieredEnchantmentMenu.OPTIONS_COUNT; i++) {
            int xpCost = this.menu.xpCosts[i];
            if (xpCost == 0) {
                drawDisabledSlots(graphics, i, i + 1);
                continue;
            }

            int x = this.leftPos + OPTION_X;
            int y = this.topPos + OPTION_Y + OPTION_H * i;
            boolean affordable = this.menu.canAfford(this.minecraft.player, xpCost, i + 1);
            boolean hovered = this.isHovering(OPTION_X, OPTION_Y + OPTION_H * i, OPTION_W, OPTION_H, mouseX, mouseY);

            int textWidth = OPTION_TEXT_WIDTH - this.font.width(String.valueOf(xpCost));
            FormattedText runes = EnchantmentNames.getInstance().getRandomName(this.font, textWidth);

            drawOptionSlot(graphics, x, y, affordable, hovered);
            drawOptionText(graphics, runes, textWidth, xpCost, x, y, affordable, hovered);
        }
    }

    private void renderSpecialOptions(GuiGraphics graphics, int mouseX, int mouseY) {
        if (this.minecraft == null || this.minecraft.player == null) {
            return;
        }
        EnchantmentNames.getInstance().initSeed(this.menu.getEnchantmentSeed());

        int x = this.leftPos + OPTION_X;
        int y = this.topPos + OPTION_Y;
        int xpCost = this.menu.xpCosts[0];
        int lapisCost = ModConfig.get().enchanting.goldenApple.lapisCost;
        boolean affordable = this.menu.canAfford(this.minecraft.player, xpCost, lapisCost);
        boolean hovered = this.isHovering(OPTION_X, OPTION_Y, OPTION_W, OPTION_H, mouseX, mouseY);

        int textWidth = OPTION_TEXT_WIDTH - this.font.width(String.valueOf(xpCost));
        FormattedText runes = EnchantmentNames.getInstance().getRandomName(this.font, textWidth);

        drawOptionSlot(graphics, x, y, affordable, hovered);
        drawOptionText(graphics, runes, textWidth, xpCost, x, y, affordable, hovered);
        drawDisabledSlots(graphics, 1, TieredEnchantmentMenu.OPTIONS_COUNT);
    }

    private void appendCosts(List<Component> list, int xpCost, int lapisCost) {
        if (this.minecraft == null || this.minecraft.player == null) {
            return;
        }

        int currentXp = this.minecraft.player.totalExperience;
        int currentLapis = this.menu.getLapisCount();
        ChatFormatting xpColor = currentXp >= xpCost ? ChatFormatting.GRAY : ChatFormatting.RED;
        ChatFormatting lapisColor = currentLapis >= lapisCost ? ChatFormatting.GRAY : ChatFormatting.RED;
        MutableComponent lapisText = lapisCost == 1 ? Component.translatable("container.enchant.lapis.one") : Component.translatable("container.enchant.lapis.many", lapisCost);
             
        list.add(CommonComponents.EMPTY);
        list.add(Component.translatable("container.enchant.cost.xp", xpCost).withStyle(xpColor));
        list.add(lapisText.withStyle(lapisColor));
    }

    private void renderRerollTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        if (this.minecraft == null || this.minecraft.player == null) {
            return;
        }

        int xpCost = ModConfig.get().enchanting.reroll.experienceCost;
        int lapisCost = ModConfig.get().enchanting.reroll.lapisCost;
        
        List<Component> list = new ArrayList<>();
        list.add(Component.translatable("container.enchant.reroll.title").withStyle(ChatFormatting.GOLD));
        if (!this.minecraft.player.isCreative()) {
            appendCosts(list, xpCost, lapisCost);
        }
        graphics.renderComponentTooltip(this.font, list, mouseX, mouseY);
    }

    private void renderSpecialTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        if (this.minecraft == null || this.minecraft.player == null) {
            return;
        }
    
        int xpCost = this.menu.xpCosts[0];
        int lapisCost = ModConfig.get().enchanting.goldenApple.lapisCost;
        if (xpCost <= 0 || !this.isHovering(OPTION_X, OPTION_Y, OPTION_W, OPTION_H - 2, mouseX, mouseY)) {
            return;
        }

        List<Component> list = new ArrayList<>();
        list.add(Items.ENCHANTED_GOLDEN_APPLE.getDescription().copy().withStyle(ChatFormatting.YELLOW));
        if (!this.minecraft.player.isCreative()) {
            appendCosts(list, xpCost, lapisCost);
        }
        graphics.renderComponentTooltip(this.font, list, mouseX, mouseY);
    }

    private void renderStandardTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        if (this.minecraft == null || this.minecraft.player == null || this.minecraft.level == null) {
            return;
        }
        
        Registry<Enchantment> registry = this.minecraft.level.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        for (int i = 0; i < TieredEnchantmentMenu.OPTIONS_COUNT; i++) {
            int xpCost = this.menu.xpCosts[i];
            int clueId = this.menu.enchantClue[i];
            int clueLevel = this.menu.levelClue[i];
            
            Optional<Holder.Reference<Enchantment>> holder = registry.getHolder(clueId);
            if (holder.isEmpty() || xpCost <= 0 || clueLevel < 0) {
                continue;
            }
            if (!this.isHovering(OPTION_X, OPTION_Y + OPTION_H * i, OPTION_W, OPTION_H - 2, mouseX, mouseY)) {
                continue;
            }
            
            List<Component> list = new ArrayList<>();
            list.add(Component.translatable("container.enchant.clue", Enchantment.getFullname(holder.get(), clueLevel)).withStyle(ChatFormatting.WHITE));
            if (!this.minecraft.player.isCreative()) {
                appendCosts(list, xpCost, i + 1);
            }
            graphics.renderComponentTooltip(this.font, list, mouseX, mouseY);
        }
    }
}
