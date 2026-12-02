package wni.kart.pipex.network;

import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public class PipeXNetwork {
    public static final SimpleNetworkWrapper INSTANCE = NetworkRegistry.INSTANCE.newSimpleChannel("@{MOD_ID}");

    public static void init() {
        INSTANCE.registerMessage(PacketCycleRedstone.Handler.class, PacketCycleRedstone.class, 0, Side.SERVER);
    }
}
