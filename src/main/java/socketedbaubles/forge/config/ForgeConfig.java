package socketedbaubles.forge.config;

import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import socketedbaubles.SocketedBaublesCommon;

@Config(modid = SocketedBaublesCommon.MODID)
public class ForgeConfig {

    @Config.Comment(
            "Default amount of socket rolls for the BAUBLE socketable item type" + "\n" +
            "Requires Socketed's \"Allow Forced Socketable Item Types\" to be enabled")
    @Config.Name("Bauble Socket Rolls")
    @Config.RangeInt(min = 0)
    @Config.RequiresMcRestart
    public static int baubleSocketRolls = 3;

    @Mod.EventBusSubscriber(modid = SocketedBaublesCommon.MODID)
    private static class EventHandler {

        @SubscribeEvent
        public static void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
            if(event.getModID().equals(SocketedBaublesCommon.MODID)) {
                ConfigManager.sync(SocketedBaublesCommon.MODID, Config.Type.INSTANCE);
            }
        }
    }
}