package bleach.a32k;

import bleach.a32k.module.ModuleManager;
import bleach.a32k.module.modules.Aura;
import bleach.a32k.module.modules.AutoLog;
import bleach.a32k.module.modules.AutoTotem;
import bleach.a32k.module.modules.AutoWither;
import bleach.a32k.module.modules.ClickGui;
import bleach.a32k.module.modules.CrystalAura;
import bleach.a32k.module.modules.CrystalAura2;
import bleach.a32k.module.modules.DispenserAura;
import bleach.a32k.module.modules.ElytraFly;
import bleach.a32k.module.modules.ElytraReplace;
import bleach.a32k.module.modules.Gui;
import bleach.a32k.module.modules.HoleFiller;
import bleach.a32k.module.modules.HoleFinderESP;
import bleach.a32k.module.modules.HopperNuker;
import bleach.a32k.module.modules.HopperRadius;
import bleach.a32k.module.modules.InvSorter;
import bleach.a32k.module.modules.NBTViewer;
import bleach.a32k.module.modules.ObsidianTrap;
import bleach.a32k.module.modules.Peek;
import bleach.a32k.module.modules.PearlViewer;
import bleach.a32k.module.modules.PlayerRadar;
import bleach.a32k.module.modules.RuhamaOntop;
import bleach.a32k.module.modules.ShulkerAura;
import bleach.a32k.module.modules.StashFinder;
import bleach.a32k.module.modules.StrengthESP;
import bleach.a32k.module.modules.Surround;
import bleach.a32k.module.modules.TreeAura;
import bleach.a32k.module.modules.Welcomer;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

import java.nio.file.Path;

@Mod(modid = "ruhama", name = "Ruhama", version = "0.7-reconstruction",
        acceptedMinecraftVersions = "[1.12.2]", clientSideOnly = true)
public final class Ruhama {
    private ModuleManager modules;
    private InvSorter invSorter;
    private Peek peek;
    private StashFinder stashFinder;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        Path legacy = Minecraft.getMinecraft().mcDataDir.toPath().resolve("bleach");
        modules = new ModuleManager(event.getModConfigurationDirectory().toPath()
                .resolve("ruhama").resolve("client.properties"), legacy, event.getModLog());
        invSorter = new InvSorter(legacy, event.getModLog());
        peek = new Peek();
        stashFinder = new StashFinder(legacy, event.getModLog());
        modules.register(new Aura(legacy));
        modules.register(new AutoLog());
        modules.register(new AutoTotem());
        modules.register(new AutoWither());
        modules.register(new ClickGui(modules));
        modules.register(new CrystalAura());
        modules.register(new CrystalAura2());
        modules.register(new DispenserAura());
        modules.register(new ElytraFly());
        modules.register(new ElytraReplace());
        modules.register(new Gui(modules));
        modules.register(new HoleFiller());
        modules.register(new HoleFinderESP());
        modules.register(new HopperNuker());
        modules.register(new HopperRadius());
        modules.register(invSorter);
        modules.register(new NBTViewer());
        modules.register(new ObsidianTrap());
        modules.register(new PearlViewer());
        modules.register(peek);
        modules.register(new PlayerRadar());
        modules.register(new RuhamaOntop());
        modules.register(new ShulkerAura());
        modules.register(stashFinder);
        modules.register(new StrengthESP());
        modules.register(new Surround());
        modules.register(new TreeAura());
        modules.register(new Welcomer());
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        modules.load();
        MinecraftForge.EVENT_BUS.register(modules);
        MinecraftForge.EVENT_BUS.register(peek);
        invSorter.registerCommand();
        stashFinder.registerCommand();
    }
}
