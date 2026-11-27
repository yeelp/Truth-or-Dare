package yeelp.truthordare.model.dares;

import yeelp.truthordare.util.DimensionVariant;

public final class NetherToolsmithDare extends AbstractToolsmithDare {
    @Override
    protected ToolMaterial[] getValidToolMaterials() {
        return new ToolMaterial[] {ToolMaterial.GOLD, ToolMaterial.WOOD};
    }

    @Override
    public DimensionVariant getSpecificDimension() {
        return DimensionVariant.NETHER;
    }
}
