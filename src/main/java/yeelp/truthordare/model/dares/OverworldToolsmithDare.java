package yeelp.truthordare.model.dares;

import yeelp.truthordare.util.DimensionVariant;

import java.util.EnumSet;

public final class OverworldToolsmithDare extends AbstractToolsmithDare {
    @Override
    protected ToolMaterial[] getValidToolMaterials() {
        return new ToolMaterial[] {ToolMaterial.COPPER, ToolMaterial.WOOD};
    }

    @Override
    protected ToolType[] getValidToolType(ToolMaterial currentMaterial) {
        return currentMaterial == ToolMaterial.COPPER ? EnumSet.complementOf(EnumSet.of(ToolType.SPEAR)).toArray(ToolType[]::new) : super.getValidToolType(currentMaterial);
    }

    @Override
    public DimensionVariant getSpecificDimension() {
        return DimensionVariant.OVERWORLD;
    }
}
