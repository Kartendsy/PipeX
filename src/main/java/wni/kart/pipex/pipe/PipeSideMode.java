package wni.kart.pipex.pipe;

import net.minecraft.util.IStringSerializable;

public enum PipeSideMode implements IStringSerializable {
    NONE("none"),
    CONNECTED("connected"),
    EXTRACT("extract");

    private final String name;

    PipeSideMode(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return this.name;
    }
}
