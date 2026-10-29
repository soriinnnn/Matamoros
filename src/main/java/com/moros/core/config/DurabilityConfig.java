package com.moros.core.config;

public class DurabilityConfig {
    public ArmorConfig armor = new ArmorConfig();
    public MaterialsConfig materials = new MaterialsConfig();

    public static class ArmorConfig {
        public float globalMultiplier = 1.0F;
        public float chainmailMultiplier = 0.5F;
        public PieceMultipliersConfig pieceMultipliers = new PieceMultipliersConfig();

        public boolean validate() {
            if (this.pieceMultipliers == null) {
                this.pieceMultipliers = new PieceMultipliersConfig();
                return true;
            }
            return false;
        }
    }

    public static class PieceMultipliersConfig {
        public int boots = 4;
        public int helmet = 5;
        public int leggings = 7;
        public int chestplate = 8;
    }

    public static class MaterialsConfig {
        public int wood = 15;
        public int leather = 15;
        public int stone = 25;
        public int flint = 40;
        public int gold = 30;
        public int copper = 40;
        public int silver = 40;
        public int iron = 60;
        public int ancientMetal = 28;
        public int diamond = 150;
        public int netherite = 250;
        public int mithril = 500;
        public int adamantium = 1500;
    }

    public boolean validate() {
        boolean modified = false;
        if (this.armor == null) {
            this.armor = new ArmorConfig();
            modified = true;
        }
        modified |= this.armor.validate();
        if (this.materials == null) {
            this.materials = new MaterialsConfig();
            modified = true;
        }
        return modified;
    }
}
