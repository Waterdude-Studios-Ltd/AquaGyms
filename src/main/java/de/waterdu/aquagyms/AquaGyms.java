package de.waterdu.aquagyms;

import com.google.common.collect.Maps;
import com.mojang.brigadier.CommandDispatcher;
import com.pixelmonmod.pixelmon.api.pokemon.export.PokemonConverterRegistry;
import com.pixelmonmod.pixelmon.quests.QuestRegistry;
import de.waterdu.aquagyms.api.FixedShowdownConverter;
import de.waterdu.aquagyms.api.GymBattleProperty;
import de.waterdu.aquagyms.api.quests.BecomeLeaderObjective;
import de.waterdu.aquagyms.api.quests.DefeatGymObjective;
import de.waterdu.aquagyms.api.quests.HasBadgesObjective;
import de.waterdu.aquagyms.command.Command;
import de.waterdu.aquagyms.command.FeedTextCommand;
import de.waterdu.aquagyms.editor.generic.TextListener;
import de.waterdu.aquagyms.event.Events;
import de.waterdu.aquagyms.gym.BattleWatcher;
import de.waterdu.aquagyms.gym.queue.Queue;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.FileHelper;
import de.waterdu.aquagyms.helper.SelectionHelper;
import de.waterdu.aquagyms.placeholder.BadgeCount;
import de.waterdu.aquagyms.placeholder.LastBadge;
import de.waterdu.aquagyms.placeholder.LeaderOf;
import de.waterdu.atlantis.command.AtlantisCommand;
import de.waterdu.atlantis.file.AtlantisConfigProxy;
import de.waterdu.atlantis.trident.Trident;
import de.waterdu.atlantis.util.concurrency.AtlantisThreadPool;
import de.waterdu.atlantis.util.placeholder.AtlantisPlaceholderProxy;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.BusBuilder;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.util.Map;

@Mod(AquaGyms.MODID)
public class AquaGyms {

    public static final String MODVERSION = "${mc_version}-${mod_version}-universal";
    public static final String MODID = "${mod_id}";
    public static final String MODNAME = "${mod_name}";

    public static AquaGyms INSTANCE;

    public static File ROOT_DIR;

    public static final AtlantisConfigProxy.Impl CONFIG = AtlantisConfigProxy.of(AquaGyms.MODID);
    public static final AtlantisThreadPool THREAD_POOL = AtlantisThreadPool.createNewThreadPool(AquaGyms.MODNAME, 2, true);
    public static Events EVENTS;
    public static TextListener TEXT_LISTENER;
    public static Queue QUEUE;
    public static BattleWatcher BATTLE_WATCHER;

    public static Logger LOG = LogManager.getLogger(AquaGyms.MODNAME);
    public static final IEventBus EVENT_BUS = BusBuilder.builder().build();

    public static final Map<String, AtlantisCommand> COMMANDS = Maps.newHashMap();

    public AquaGyms() throws AtlantisChecker.AtlantisNotFoundException {
        AtlantisChecker.check();
        AquaGyms.INSTANCE = this;
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        bus.addListener(AquaGyms::init);
        bus.addListener(AquaGyms::postInit);
    }

    @SubscribeEvent
    public static void init(final FMLCommonSetupEvent event) {
        AquaGyms.LOG.info(AquaGyms.MODNAME + " starting initialization.");

        Trident.registerModLoadingContext();

        MinecraftForge.EVENT_BUS.register(AquaGyms.INSTANCE);

        AquaGyms.ROOT_DIR = new File(".");
        File logDirectory = new File(AquaGyms.ROOT_DIR + "/logs");
        logDirectory.mkdir();
        FileHelper.LOG_FILE = new File(logDirectory, "aquagyms.csv");

        FileHelper.tidyGyms();

        SelectionHelper.bootstrap();
        QuestRegistry.registerObjectives(new BecomeLeaderObjective(), new HasBadgesObjective(), new DefeatGymObjective());
        GymBattleProperty.register();

        AquaGyms.EVENTS = new Events();
        AquaGyms.QUEUE = new Queue();
        AquaGyms.TEXT_LISTENER = new TextListener();
        AquaGyms.BATTLE_WATCHER = new BattleWatcher();

        FixedShowdownConverter showdownConverter = PokemonConverterRegistry.registerConverter("aquagyms_showdown", new FixedShowdownConverter());
        AquaGyms.CONFIG.enqueue(() -> {
            if(Config.settings().isUseFixedShowdownConverter()) {
                PokemonConverterRegistry.setDefault(showdownConverter);
            }
        });

        AtlantisPlaceholderProxy.register(AquaGyms.MODID, AquaGyms.MODNAME, new BadgeCount(), ServerPlayer.class);
        AtlantisPlaceholderProxy.register(AquaGyms.MODID, AquaGyms.MODNAME, new LastBadge(), ServerPlayer.class);
        AtlantisPlaceholderProxy.register(AquaGyms.MODID, AquaGyms.MODNAME, new LeaderOf(), ServerPlayer.class);
    }

    @SubscribeEvent
    public void onRegisterCommands(final RegisterCommandsEvent event) {
        this.registerCommand(event.getDispatcher(), new Command());
        this.registerCommand(event.getDispatcher(), new FeedTextCommand());
    }

    private void registerCommand(CommandDispatcher<CommandSourceStack> dispatcher, AtlantisCommand command) {
        command.register(dispatcher);
        AquaGyms.COMMANDS.put(command.getName(), command);
    }

    @SubscribeEvent
    public static void postInit(final FMLLoadCompleteEvent event) {
        AquaGyms.LOG.info(AquaGyms.MODNAME + " initialized successfully.");
    }
}
