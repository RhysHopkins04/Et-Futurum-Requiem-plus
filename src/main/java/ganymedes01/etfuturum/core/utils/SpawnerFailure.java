package ganymedes01.etfuturum.core.utils;

import net.minecraft.tileentity.MobSpawnerBaseLogic;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;

import java.util.IdentityHashMap;
import java.util.concurrent.TimeUnit;

/** Transient per-spawner backoff. Never change the saved delay or spawn data. */
public final class SpawnerFailure {
    private final long started = System.nanoTime();

    public SpawnerFailure(MobSpawnerBaseLogic logic, String operation, RuntimeException failure) {
        // RenderManager can wrap fatal errors in a ReportedException.
        IdentityHashMap<Throwable, Boolean> seen = new IdentityHashMap<>();
        for (Throwable cause = failure; cause != null && seen.put(cause, true) == null; cause = cause.getCause()) {
            if (cause instanceof Error) throw (Error) cause;
        }
        World world = logic.getSpawnerWorld();
        String side = world == null ? "no world" : (world.isRemote ? "client" : "server")
                + (world.provider == null ? "" : " dimension " + world.provider.dimensionId);
        LogManager.getLogger("EtFuturum").error("Spawner " + operation + " failed on " + side
                + " at " + logic.getSpawnerX() + "," + logic.getSpawnerY() + "," + logic.getSpawnerZ()
                + ". Retrying in 30 seconds.", failure);
    }

    public boolean waiting() {
        return System.nanoTime() - started < TimeUnit.SECONDS.toNanos(30);
    }
}
