package socketedbaubles.forge;

import net.minecraftforge.fml.common.Mod;
import socketedbaubles.SocketedBaublesCommon;

@Mod(
        modid = SocketedBaublesCommon.MODID,
        name = SocketedBaublesCommon.MODNAME,
        version = SocketedBaublesCommon.VERSION,
        dependencies = "required-after:socketed@[1.1.0,);required-after:baubles"
)
public class SocketedBaublesForge {

    @Mod.Instance(SocketedBaublesCommon.MODID)
    public static SocketedBaublesForge instance;
}