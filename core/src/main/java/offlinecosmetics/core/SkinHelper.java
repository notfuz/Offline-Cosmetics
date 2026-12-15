package offlinecosmetics.core;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SkinHelper {
  private static final long RETRY_DELAY_MS = 60_000L;

  // Written from an async thread and read on the client thread.
  private static final Map<String, Object> cachedProfiles = new ConcurrentHashMap<>();
  private static final Map<String, Boolean> loadingFlags = new ConcurrentHashMap<>();
  private static final Map<String, Long> retryAt = new ConcurrentHashMap<>();

  /** True while a fetch is running, and for a while after one failed, so it is not retried every frame. */
  public static boolean isProfileLoading(String name) {
    if (loadingFlags.getOrDefault(name, false)) {
      return true;
    }

    Long at = retryAt.get(name);
    return at != null && System.currentTimeMillis() < at;
  }

  /** Marks a fetch as started (true) or as failed (false, which starts the retry cool-down). */
  public static void setProfileLoading(String name, boolean loading) {
    loadingFlags.put(name, loading);
    if (loading) {
      retryAt.remove(name);
    } else {
      retryAt.put(name, System.currentTimeMillis() + RETRY_DELAY_MS);
    }
  }

  public static Object getCachedProfile(String name) {
    return cachedProfiles.get(name);
  }

  public static void cacheProfile(String name, Object profile) {
    if (profile == null) {
      cachedProfiles.remove(name);
    } else {
      cachedProfiles.put(name, profile);
    }
  }
}
