package de.waterdu.aquagyms;

import de.waterdu.aquagyms.command.Command;
import de.waterdu.aquagyms.command.FeedTextCommand;
import de.waterdu.aquagyms.editor.generic.TextListener;
import de.waterdu.aquagyms.event.Events;
import de.waterdu.aquagyms.gym.BattleWatcher;
import de.waterdu.aquagyms.gym.queue.Queue;
import de.waterdu.aquagyms.helper.FileHelper;
import de.waterdu.aquagyms.placeholder.BadgeCount;
import de.waterdu.aquagyms.placeholder.LastBadge;
import de.waterdu.aquagyms.placeholder.LeaderOf;
import de.waterdu.atlantis.file.AtlantisConfigProxy;
import de.waterdu.atlantis.mod.Mods;
import de.waterdu.atlantis.mod.wrapper.modloader.mod.ModInfo;
import de.waterdu.atlantis.trident.Tine;
import de.waterdu.atlantis.trident.TridentLogger;
import de.waterdu.atlantis.util.concurrency.AtlantisThreadPool;
import de.waterdu.atlantis.util.java.ExceptionUtils;
import de.waterdu.atlantis.util.java.interfaces.Lazy;
import de.waterdu.atlantis.util.placeholder.AtlantisPlaceholderProxy;
import net.minecraft.server.level.ServerPlayer;

import java.io.File;

@Tine
public final class AquaGyms {

    public static final String ID = "aquagyms";
    public static final String NAME = "AquaGyms";

    public static final Lazy<String> VERSION = Lazy.of(() -> Mods.modLoader().mods().stream().filter(mod -> mod.id().equals(AquaGyms.ID)).map(ModInfo::version).findFirst().orElse("unknown"));

    public static final AtlantisConfigProxy.Impl CONFIG = AtlantisConfigProxy.of(AquaGyms.ID);
    public static final AtlantisThreadPool THREAD_POOL = AtlantisThreadPool.createNewThreadPool(AquaGyms.NAME, 2, true);

    public static Events EVENTS;
    public static TextListener TEXT_LISTENER;
    public static Queue QUEUE;
    public static BattleWatcher BATTLE_WATCHER;

    private AquaGyms() {
        ExceptionUtils.throwCannotInstantiateClassException();
    }

    public static String version() {
        return VERSION.get();
    }

    @Tine.Barb
    static void barb() {
        var logDirectory = new File("logs");
        logDirectory.mkdirs();
        FileHelper.LOG_FILE = new File(logDirectory, "aquagyms.csv");

        FileHelper.tidyGyms();

        AquaGyms.EVENTS = new Events();
        AquaGyms.QUEUE = new Queue();
        AquaGyms.TEXT_LISTENER = new TextListener();
        AquaGyms.BATTLE_WATCHER = new BattleWatcher();

        new Command().register();
        new FeedTextCommand().register();

        AtlantisPlaceholderProxy.register(AquaGyms.ID, AquaGyms.NAME, new BadgeCount(), ServerPlayer.class);
        AtlantisPlaceholderProxy.register(AquaGyms.ID, AquaGyms.NAME, new LastBadge(), ServerPlayer.class);
        AtlantisPlaceholderProxy.register(AquaGyms.ID, AquaGyms.NAME, new LeaderOf(), ServerPlayer.class);

        TridentLogger.info(AquaGyms.NAME + " initialized successfully.");
    }
}
