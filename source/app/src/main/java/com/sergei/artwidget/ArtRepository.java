package com.sergei.artwidget;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.net.URL;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.regex.Pattern;

public class ArtRepository {
    public static final String PREFS = "art_widget_prefs";
    private static final String KEY_HISTORY = "history";
    private static final String KEY_INDEX = "history_index";
    private static final String KEY_CATALOG = "wikidata_catalog";
    private static final String KEY_QUEUE = "catalog_queue_v9"; // legacy
    private static final String KEY_QUEUE_INDEX = "catalog_queue_index_v9"; // legacy
    private static final String KEY_QUEUE_FILTER = "catalog_queue_filter_v10";
    private static final String KEY_QUEUE_ALL = "catalog_queue_all_v10";
    private static final String KEY_QUEUE_ADULT = "catalog_queue_adult_v10";
    private static final String KEY_QUEUE_FILTER_INDEX = "catalog_queue_filter_index_v10";
    private static final String KEY_QUEUE_ALL_INDEX = "catalog_queue_all_index_v10";
    private static final String KEY_QUEUE_ADULT_INDEX = "catalog_queue_adult_index_v10";
    private static final String KEY_V10_READY = "v10_ready";
    private static final String KEY_V11_2_READY = "v11_2_ready";
    private static final String KEY_V11_3_READY = "v11_3_ready";
    private static final String KEY_V11_4_READY = "v11_4_ready";
    private static final String KEY_ADULT_CATALOG_OFFSET = "adult_catalog_offset_v11_4";
    private static final String KEY_ADULT_CATALOG_END = "adult_catalog_end_v11_4";
    private static final String KEY_ADULT_CONFIRMED = "adult_confirmed_v11_4";
    private static final String KEY_UNAVAILABLE_IMAGES = "unavailable_images_v11_5";
    private static final String KEY_CATALOG_OFFSET = "catalog_offset_v9";
    private static final String KEY_CATALOG_END = "catalog_end_v9";
    private static final String KEY_FAVORITES = "favorites_v9";
    private static final String KEY_DISLIKES = "dislikes_v9";
    private static final String KEY_CONTENT_MODE = "content_mode_v9";
    private static final String KEY_MIGRATED = "migrated_v9";
    private static final String KEY_LAST_FETCH = "last_fetch_millis";
    private static final String KEY_CURRENT = "current_entry_v9";
    private static final String KEY_CATALOG_COUNT = "catalog_count_v9";
    private static final String KEY_HISTORY_COUNT = "history_count_v9";
    private static final String KEY_CACHE_COUNT = "cache_count_v9";
    private static final String KEY_CACHE_INDEX = "cache_index_v12_3_3";
    private static final String KEY_WIFI_ONLY = "wifi_only_v11_8";
    // Keep the stored preference key across upgrades.
    private static final String KEY_ONLY_NEW_MODE = "manual_network_only_v12_4_3";
    private static final String KEY_CATALOG_UPDATE_STATUS = "catalog_update_status_v11_8";
    private static final String KEY_CATALOG_UPDATE_AT = "catalog_update_at_v11_8";
    private static final String KEY_CATALOG_GENERAL_STATUS = "catalog_general_status_v11_8";
    private static final String KEY_CATALOG_ADULT_STATUS = "catalog_adult_status_v11_8";
    private static final String KEY_LAST_CATALOG_PREFETCH = "last_catalog_prefetch_v11_8";
    private static final String KEY_MANUAL_PREFETCH_STATUS = "manual_prefetch_status_v12_4";
    private static final String KEY_V12_INITIALIZED = "v12_initialized";
    private static final String KEY_V12_1_CATALOGS_IMPORTED = "v12_1_catalogs_imported";
    private static final String KEY_V12_2_CATALOGS_IMPORTED = "v12_2_catalogs_imported";
    private static final String KEY_V12_3_SEARCH_FIX = "v12_3_search_fix";
    private static final String KEY_V12_3_WIKIPEDIA_DESCRIPTIONS = "v12_3_wikipedia_descriptions";
    private static final String KEY_V12_3_1_BUNDLED_CATALOGS = "v12_3_1_bundled_catalogs";
    private static final String KEY_V12_3_2_CATALOG_REPAIR = "v12_3_2_catalog_repair";
    private static final String KEY_V12_3_3_DIRECT_CATALOG = "v12_3_3_direct_catalog";
    private static final String KEY_V14_STARTER_GALLERY_REMOVED = "v14_starter_gallery_removed";
    private static final String KEY_FILTER_CATALOG_COUNT = "filter_catalog_count_v12";
    private static final String KEY_NSFW_CATALOG_COUNT = "nsfw_catalog_count_v12";
    private static final String KEY_V14_1_DYNAMIC_NSFW = "v14_1_dynamic_nsfw";
    private static final String KEY_V14_1_2_ARTIST_METADATA = "v14_1_2_artist_metadata";
    private static final String KEY_V14_1_3_ARTIST_METADATA = "v14_1_3_artist_metadata";
    private static final String KEY_UNAVAILABLE_UNTIL = "unavailable_until_v14_1";
    private static final String KEY_GALLERY_CACHE_LIMIT_STEP = "gallery_cache_limit_step_v14_2";
    private static final String KEY_BILINGUAL_INDEX_CURSOR = "bilingual_index_cursor_v14_3_1";
    private static final String KEY_BILINGUAL_INDEX_COMPLETE = "bilingual_index_complete_v14_3_1";
    private static final String KEY_BILINGUAL_INDEX_SIZE = "bilingual_index_size_v14_3_1";
    private static final String KEY_V14_3_1_LANGUAGE_REPAIR = "v14_3_1_language_repair";
    private static final String DEVICE_MARKER_FILE = "artwidget_device_initialized_v14_3";

    public static final int CONTENT_FILTER = 0;
    public static final int CONTENT_ALL = 1;
    public static final int CONTENT_ADULT_ONLY = 2;
    /** Аварийный верхний предел; основной лимит задаётся объёмом кэша. */
    public static final int MAX_CACHE_FILES = 100000;
    public static final int GALLERY_CACHE_LIMIT_MAX_STEP = 51;
    public static final int GALLERY_CACHE_INFINITY_STEP = 51;
    public static final int GALLERY_CACHE_STEP_MB = 100;
    public static final int DEFAULT_GALLERY_CACHE_STEP = 10;
    private static final long STORAGE_RESERVE_BYTES = 160L * 1024L * 1024L;
    private static final int MAX_HISTORY_RECORDS = 5000;
    private static final int PAGE_SIZE = 80;
    private static final int ADULT_PAGE_SIZE = 40;
    private static final int MAX_PAGE_ATTEMPTS_PER_UPDATE = 3;
    private static final int MAX_ADULT_PAGE_ATTEMPTS_PER_UPDATE = 1;
    private static final int MAX_GENERAL_CANDIDATE_ATTEMPTS = 12;
    private static final int MAX_ADULT_CANDIDATE_ATTEMPTS = 30;
    private static final int RECENT_ARTISTS = 4;
    private static final int RECENT_TITLES = 8;
    private static final Pattern DIACRITICS = Pattern.compile("\\p{M}+");
    private static final Pattern WORD_BREAKS = Pattern.compile("[^\\p{L}\\p{N}]+");
    private static final Pattern JUDGEMENT = Pattern.compile("\\bjudgement\\b");
    private static final long TEMP_UNAVAILABLE_MS = 24L * 60L * 60L * 1000L;
    private static final String USER_AGENT = "ArtWidget/14.3.2 Android; exact Wikipedia catalog; contact enricherusa@gmail.com";

    private static final Object DATA_LOCK = new Object();
    private static final Object NETWORK_LOCK = new Object();
    private static final Object INIT_LOCK = new Object();

    private final Context context;
    private final SharedPreferences prefs;
    private final CatalogStore catalogStore;
    private final Random random = new Random();

    public ArtRepository(Context context) {
        this.context = context.getApplicationContext();
        this.prefs = this.context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        this.catalogStore = new CatalogStore(this.context);
    }

    /**
     * Проверяет встроенный каталог, но не импортирует его в SQLite.
     * Assets остаются неизменяемым резервным источником и читаются напрямую.
     */
    public void initializeStorageInBackground() throws Exception {
        synchronized (INIT_LOCK) {
            removeLegacyStarterGalleryIfNeeded();

            if (!prefs.getBoolean(KEY_V12_3_3_DIRECT_CATALOG, false)) {
                try { migrateIfNeeded(); } catch (Exception ignored) { }
                try { ensureV10Ready(); } catch (Exception ignored) { }
                try { ensureV11_2Ready(); } catch (Exception ignored) { }
                try { ensureV11_3Ready(); } catch (Exception ignored) { }
                try { ensureV11_4Ready(); } catch (Exception ignored) { }
                synchronized (DATA_LOCK) { clearModeQueuesLocked(); }
                prefs.edit()
                        .putBoolean(KEY_V12_INITIALIZED, true)
                        .putBoolean(KEY_V12_3_SEARCH_FIX, true)
                        .putBoolean(KEY_V12_3_WIKIPEDIA_DESCRIPTIONS, true)
                        .putBoolean(KEY_V12_3_3_DIRECT_CATALOG, true)
                        .remove(KEY_V12_3_1_BUNDLED_CATALOGS)
                        .remove(KEY_V12_3_2_CATALOG_REPAIR)
                        .apply();
            }

            if (!prefs.getBoolean(KEY_V14_1_DYNAMIC_NSFW, false)) {
                catalogStore.replaceAll(new ArrayList<>());
                prefs.edit()
                        .putBoolean(KEY_V14_1_DYNAMIC_NSFW, true)
                        .remove(KEY_UNAVAILABLE_IMAGES)
                        .remove(KEY_UNAVAILABLE_UNTIL)
                        .apply();
                synchronized (DATA_LOCK) { clearModeQueuesLocked(); }
            }

            if (!prefs.getBoolean(KEY_V14_1_2_ARTIST_METADATA, false)) {
                prefs.edit().putBoolean(KEY_V14_1_2_ARTIST_METADATA, true).apply();
                CatalogWorkScheduler.scheduleNsfwDiscovery(context, true);
            }

            if (!prefs.getBoolean(KEY_V14_1_3_ARTIST_METADATA, false)) {
                // Повторно обходим категории, чтобы заменить ранее сохранённые имена,
                // вырезанные из вступительного предложения, структурированными данными
                // из P170 или поля Artist/Художник карточки Wikipedia.
                prefs.edit().putBoolean(KEY_V14_1_3_ARTIST_METADATA, true).apply();
                CatalogWorkScheduler.scheduleNsfwDiscovery(context, true);
            }

            if (!prefs.getBoolean(KEY_V14_3_1_LANGUAGE_REPAIR, false)) {
                repairLocalizedMetadataV1431();
                prefs.edit()
                        .putBoolean(KEY_V14_3_1_LANGUAGE_REPAIR, true)
                        .remove("bilingual_index_cursor_v14_3")
                        .remove(KEY_BILINGUAL_INDEX_CURSOR)
                        .remove(KEY_BILINGUAL_INDEX_COMPLETE)
                        .remove(KEY_BILINGUAL_INDEX_SIZE)
                        .apply();
                CatalogWorkScheduler.scheduleBilingualReindex(context, true);
            }

            List<ArtEntry> catalog = getBundledCatalogEntries();
            int safeCount = 0;
            int adultCount = 0;
            for (ArtEntry entry : catalog) {
                if (entry.explicitContent) adultCount++;
                else safeCount++;
            }
            if (safeCount == 0 || adultCount == 0) {
                throw new IllegalStateException(I18n.t(context, "Встроенный каталог пуст", "The bundled catalog is empty"));
            }

            prefs.edit()
                    .putInt(KEY_CATALOG_COUNT, safeCount + adultCount)
                    .putInt(KEY_FILTER_CATALOG_COUNT, safeCount)
                    .putInt(KEY_NSFW_CATALOG_COUNT, adultCount)
                    .apply();
            setCatalogPartStatus(false, "локально " + safeCount + " записей");
            setCatalogPartStatus(true, "локально " + adultCount + " записей; категории Wikipedia можно обновить вручную");
            setCatalogUpdateStatus("Каталог готов; стартовая картина — «Сотворение Адама»");
        }
    }

    /** Сбрасывает только очередь показа. Каталог в assets не нуждается в восстановлении. */
    public String repairBundledCatalog() throws Exception {
        initializeStorageInBackground();
        synchronized (DATA_LOCK) {
            clearModeQueuesLocked();
        }
        return "Очередь каталога будет сформирована заново";
    }

    List<ArtEntry> getBundledCatalogEntries() throws IOException {
        try {
            List<ArtEntry> bundled = PreloadedCatalogImporter.loadAll(context);
            List<ArtEntry> dynamic = catalogStore.getAll();
            LinkedHashMap<String, ArtEntry> merged = new LinkedHashMap<>();
            for (ArtEntry entry : bundled) merged.put(entry.canonicalKey(), entry);
            for (ArtEntry entry : dynamic) {
                String key = entry.canonicalKey();
                ArtEntry existing = merged.get(key);
                if (existing == null) {
                    merged.put(key, entry);
                    continue;
                }
                // Проверенная встроенная запись имеет приоритет. Для двух
                // динамических записей предпочтительна русская статья.
                boolean existingBundled = safe(existing.genreLabel).toLowerCase(Locale.ROOT).contains("bundled-");
                boolean candidateRussian = safe(entry.sourceUrl).contains("ru.wikipedia.org/wiki/");
                boolean existingRussian = safe(existing.sourceUrl).contains("ru.wikipedia.org/wiki/");
                if (entry.explicitContent && !existing.explicitContent) {
                    // Категория обнажённой живописи имеет приоритет именно
                    // для классификации: такая работа не должна попадать в «Фильтр».
                    merged.put(key, copyWithExplicit(existing, true,
                            appendGenreMarker(existing.genreLabel, "dynamic-nsfw")));
                } else if (!existingBundled && candidateRussian && !existingRussian) {
                    merged.put(key, entry);
                }
            }
            return new ArrayList<>(merged.values());
        } catch (Exception e) {
            throw new IOException(I18n.t(context, "Не удалось прочитать каталог", "Could not read the catalog"), e);
        }
    }

    private String appendGenreMarker(String genre, String marker) {
        String base = safe(genre).trim();
        String value = safe(marker).trim();
        if (value.isEmpty() || base.toLowerCase(Locale.ROOT).contains(value.toLowerCase(Locale.ROOT))) return base;
        return base.isEmpty() ? value : base + ", " + value;
    }

    private ArtEntry copyWithExplicit(ArtEntry source, boolean explicit, String genre) {
        return new ArtEntry(source.qid, source.title, source.artist, source.description,
                source.titleRu, source.titleEn, source.artistRu, source.artistEn,
                source.descriptionRu, source.descriptionEn, source.sourceLanguage,
                source.imageUrl, source.originalImageUrl, source.localPath, source.sourceUrl,
                source.instanceLabel, source.materialLabel, genre,
                source.addedAt, source.lastShownAt, source.showCount, explicit);
    }

    private boolean hasUsableCatalogForMode(int mode) {
        try {
            int safeCount = 0;
            int adultCount = 0;
            for (ArtEntry entry : getBundledCatalogEntries()) {
                if (entry.explicitContent) adultCount++;
                else safeCount++;
            }
            if (mode == CONTENT_ADULT_ONLY) return adultCount > 0;
            if (mode == CONTENT_FILTER) return safeCount > 0;
            return safeCount + adultCount > 0;
        } catch (Exception e) {
            return false;
        }
    }

    private void invalidateLegacyWikiArtCacheLocked() {
        try {
            List<ArtEntry> history = readEntries(KEY_HISTORY);
            for (int i = 0; i < history.size(); i++) {
                ArtEntry entry = history.get(i);
                if (!entry.qid.startsWith("wikiart:")) continue;
                deleteFileQuietly(entry.localPath);
                history.set(i, entry.withLocalPath(""));
            }
            writeEntries(KEY_HISTORY, history);

            List<ArtEntry> favorites = readEntries(KEY_FAVORITES);
            for (int i = 0; i < favorites.size(); i++) {
                ArtEntry entry = favorites.get(i);
                if (!entry.qid.startsWith("wikiart:")) continue;
                deleteFileQuietly(entry.localPath);
                favorites.set(i, entry.withLocalPath(""));
            }
            writeEntries(KEY_FAVORITES, favorites);

            ArtEntry current = getCurrent();
            if (current != null && current.qid.startsWith("wikiart:")) {
                prefs.edit().remove(KEY_CURRENT).putInt(KEY_INDEX, -1).apply();
            }
            updateStatsLocked(history);
        } catch (Exception e) {
            AppLogger.log(context, "v12.1-cache-reset", "error", friendlyMessage(e));
        }
    }

    private void refreshCatalogCounters() {
        int safeCount = 0;
        int adultCount = 0;
        try {
            for (ArtEntry entry : getBundledCatalogEntries()) {
                if (entry.explicitContent) adultCount++;
                else safeCount++;
            }
        } catch (Exception ignored) {
            safeCount = PreloadedCatalogImporter.count(context, false);
            adultCount = PreloadedCatalogImporter.count(context, true);
        }
        prefs.edit()
                .putInt(KEY_CATALOG_COUNT, safeCount + adultCount)
                .putInt(KEY_FILTER_CATALOG_COUNT, safeCount)
                .putInt(KEY_NSFW_CATALOG_COUNT, adultCount)
                .apply();
    }

    public ArtEntry getCurrent() {
        try {
            ensureDeviceInitialization();
            String saved = prefs.getString(KEY_CURRENT, "");
            if (saved != null && !saved.trim().isEmpty()) {
                ArtEntry current = ArtEntry.fromJson(new JSONObject(saved));
                if (!isLegacyStarterEntry(current)) return current;
                return null;
            }

            return createInitialArtworkIfNeeded();
        } catch (Exception e) {
            AppLogger.log(context, "getCurrent", "error", e.getMessage());
            return null;
        }
    }


    /**
     * Android может восстановить SharedPreferences на другом устройстве. Маркер
     * хранится в noBackupFilesDir и потому не переносится. На действительно новой
     * установке текущая картинка принудительно начинается с «Сотворения Адама»,
     * а не со старого восстановленного изображения/аватарки.
     */
    private void ensureDeviceInitialization() {
        File marker = new File(context.getNoBackupFilesDir(), DEVICE_MARKER_FILE);
        if (marker.exists()) return;
        synchronized (DATA_LOCK) {
            if (marker.exists()) return;
            boolean freshInstall = false;
            try {
                android.content.pm.PackageInfo info = context.getPackageManager()
                        .getPackageInfo(context.getPackageName(), 0);
                freshInstall = Math.abs(info.lastUpdateTime - info.firstInstallTime) < 5L * 60L * 1000L;
            } catch (Exception ignored) { }
            try {
                if (freshInstall) {
                    // Сохраняем настройки, избранное и дизлайки, но не переносим
                    // текущую картину, историю показа и файловый индекс кэша.
                    prefs.edit()
                            .remove(KEY_CURRENT)
                            .putString(KEY_HISTORY, "[]")
                            .putString(KEY_CACHE_INDEX, "[]")
                            .putInt(KEY_INDEX, -1)
                            .putInt(KEY_HISTORY_COUNT, 0)
                            .putInt(KEY_CACHE_COUNT, 0)
                            .apply();
                    createInitialArtworkIfNeeded();
                }
                File parent = marker.getParentFile();
                if (parent != null && !parent.exists()) parent.mkdirs();
                if (!marker.exists()) marker.createNewFile();
            } catch (Exception e) {
                AppLogger.log(context, "device-init", "error", friendlyMessage(e));
            }
        }
    }


    private ArtEntry createInitialArtworkIfNeeded() {
        synchronized (DATA_LOCK) {
            try {
                String saved = prefs.getString(KEY_CURRENT, "");
                if (saved != null && !saved.trim().isEmpty()) return ArtEntry.fromJson(new JSONObject(saved));
                File dir = new File(context.getFilesDir(), "art_cache");
                if (!dir.exists() && !dir.mkdirs()) return null;
                File file = new File(dir, "builtin_creation_of_adam.png");
                if (!file.exists() || file.length() == 0) {
                    try (InputStream in = context.getResources().openRawResource(R.drawable.creation_of_adam_start);
                         OutputStream out = new FileOutputStream(file)) {
                        byte[] buffer = new byte[16384];
                        int read;
                        while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
                    }
                }
                ArtEntry starter = new ArtEntry(
                        "local:creation_of_adam",
                        "Сотворение Адама",
                        "Микеланджело",
                        "Фреска «Сотворение Адама» — одна из центральных сцен потолка Сикстинской капеллы в Ватикане.",
                        "Сотворение Адама",
                        "The Creation of Adam",
                        "Микеланджело",
                        "Michelangelo",
                        "Фреска «Сотворение Адама» — одна из центральных сцен потолка Сикстинской капеллы в Ватикане.",
                        "The Creation of Adam is one of the central fresco scenes on the ceiling of the Sistine Chapel.",
                        LanguageManager.RU,
                        "asset:creation_of_adam_start",
                        "asset:creation_of_adam_start",
                        file.getAbsolutePath(),
                        "https://ru.wikipedia.org/wiki/Сотворение_Адама",
                        "painting", "fresco", "builtin-initial",
                        System.currentTimeMillis(), System.currentTimeMillis(), 0, false);
                List<ArtEntry> history = readEntries(KEY_HISTORY);
                if (history.isEmpty()) {
                    history.add(starter);
                    writeEntries(KEY_HISTORY, history);
                    upsertCacheIndexLocked(starter);
                    updateStatsLocked(history);
                    prefs.edit().putInt(KEY_INDEX, 0).putString(KEY_CURRENT, starter.toJson().toString()).apply();
                } else {
                    prefs.edit().putInt(KEY_INDEX, history.size() - 1)
                            .putString(KEY_CURRENT, history.get(history.size() - 1).toJson().toString()).apply();
                    return history.get(history.size() - 1);
                }
                return starter;
            } catch (Exception e) {
                AppLogger.log(context, "initial-artwork", "error", friendlyMessage(e));
                return null;
            }
        }
    }

    private void removeLegacyStarterGalleryIfNeeded() {
        if (prefs.getBoolean(KEY_V14_STARTER_GALLERY_REMOVED, false)) return;
        synchronized (DATA_LOCK) {
            if (prefs.getBoolean(KEY_V14_STARTER_GALLERY_REMOVED, false)) return;
            try {
                List<ArtEntry> history = removeStarterEntries(readEntries(KEY_HISTORY), true);
                List<ArtEntry> cache = removeStarterEntries(readEntries(KEY_CACHE_INDEX), true);
                List<ArtEntry> favorites = removeStarterEntries(readEntries(KEY_FAVORITES), true);
                List<ArtEntry> dislikes = removeStarterEntries(readEntries(KEY_DISLIKES), true);
                writeEntries(KEY_HISTORY, history);
                writeEntries(KEY_CACHE_INDEX, cache);
                writeEntries(KEY_FAVORITES, favorites);
                writeEntries(KEY_DISLIKES, dislikes);

                File dir = new File(context.getFilesDir(), "art_cache");
                File[] files = dir.listFiles();
                if (files != null) {
                    for (File file : files) {
                        if (file != null && file.getName().startsWith("starter_")) file.delete();
                    }
                }

                ArtEntry current = null;
                String currentRaw = prefs.getString(KEY_CURRENT, "");
                if (currentRaw != null && !currentRaw.trim().isEmpty()) {
                    try { current = ArtEntry.fromJson(new JSONObject(currentRaw)); }
                    catch (Exception ignored) { }
                }
                SharedPreferences.Editor editor = prefs.edit()
                        .putBoolean(KEY_V14_STARTER_GALLERY_REMOVED, true)
                        .putInt(KEY_HISTORY_COUNT, history.size())
                        .putInt(KEY_CACHE_COUNT, cache.size());
                if (current == null || isLegacyStarterEntry(current)) {
                    if (history.isEmpty()) {
                        editor.remove(KEY_CURRENT).putInt(KEY_INDEX, -1);
                    } else {
                        int index = history.size() - 1;
                        editor.putInt(KEY_INDEX, index)
                                .putString(KEY_CURRENT, history.get(index).toJson().toString());
                    }
                } else {
                    int index = indexOfEquivalent(history, current);
                    if (index < 0) index = history.isEmpty() ? -1 : history.size() - 1;
                    editor.putInt(KEY_INDEX, index);
                    if (index >= 0) editor.putString(KEY_CURRENT, history.get(index).toJson().toString());
                    else editor.remove(KEY_CURRENT);
                }
                editor.apply();
                clearModeQueuesLocked();
            } catch (Exception e) {
                AppLogger.log(context, "v14-starter-removal", "error", friendlyMessage(e));
            }
        }
    }

    private List<ArtEntry> removeStarterEntries(List<ArtEntry> source, boolean removeRecords) {
        List<ArtEntry> result = new ArrayList<>();
        for (ArtEntry entry : source) {
            if (!isLegacyStarterEntry(entry)) {
                result.add(entry);
                continue;
            }
            deleteFileQuietly(entry.localPath);
            if (!removeRecords) result.add(entry.withLocalPath(""));
        }
        return result;
    }

    private boolean isLegacyStarterEntry(ArtEntry entry) {
        if (entry == null) return false;
        String genre = safe(entry.genreLabel).toLowerCase(Locale.ROOT);
        String path = safe(entry.localPath);
        return genre.contains("starter-filter") || genre.contains("starter-nsfw")
                || (!path.isEmpty() && new File(path).getName().startsWith("starter_"));
    }

    /** Ручное обновление с главного экрана. */
    public ArtEntry fetchNextArtworkForManualRequest() throws IOException, JSONException {
        return fetchNextArtwork();
    }

    /** Prefers unseen cached and catalog artworks before reusing a cached work. */
    private ArtEntry fetchNextUnseenArtwork() throws IOException, JSONException {
        int mode = getContentMode();
        Exception catalogError = null;
        if (!hasUsableCatalogForMode(mode)) {
            try {
                initializeStorageInBackground();
            } catch (Exception e) {
                catalogError = e;
                AppLogger.log(context, "catalog-init", "error", friendlyMessage(e));
            }
        } else {
            CatalogWorkScheduler.ensureInitialized(context);
        }
        if (!hasUsableCatalogForMode(mode)) {
            ArtEntry cached = activateCachedArtwork("catalog-unavailable", false);
            if (cached != null) return cached;
            throw new IOException(I18n.t(context, "Локальный каталог недоступен", "The local catalog is unavailable"), catalogError);
        }

        long start = System.currentTimeMillis();
        synchronized (NETWORK_LOCK) {
            ArtEntry cachedUnseen = activateCachedArtwork("only-new-cache", true);
            if (cachedUnseen != null) {
                maybeScheduleCatalogPrefetch(mode);
                return cachedUnseen;
            }

            if (!isDownloadNetworkAllowed()) {
                ArtEntry cachedFallback = activateCachedArtwork("only-new-network-fallback", false);
                if (cachedFallback != null) return cachedFallback;
                if (isWifiOnly() && hasNetwork()) throw new IOException(I18n.t(context,
                        "Разрешена загрузка только по Wi-Fi, а другой картины в кэше нет",
                        "Downloads are allowed over Wi-Fi only, and there is no other cached artwork"));
                throw new IOException(I18n.t(context,
                        "Сеть была недоступна в момент попытки, а другой картины в кэше нет",
                        "The network was unavailable during the attempt, and there is no other cached artwork"));
            }
            prefs.edit().putLong(KEY_LAST_FETCH, System.currentTimeMillis()).apply();

            List<ArtEntry> candidates = unseenNetworkCandidates(mode);
            if (candidates.isEmpty()) {
                ArtEntry cached = activateCachedArtwork("only-new-exhausted", false);
                if (cached != null) {
                    if (mode == CONTENT_ADULT_ONLY) CatalogWorkScheduler.scheduleNsfwDiscovery(context, false);
                    maybeScheduleCatalogPrefetch(mode);
                    return cached;
                }
            }
            if (candidates.isEmpty() && mode == CONTENT_ADULT_ONLY) {
                WikipediaNsfwCatalogUpdater.UpdateResult discovery =
                        new WikipediaNsfwCatalogUpdater(context).updateBatch(25, false);
                onDynamicNsfwCatalogUpdated(discovery.added, discovery.status);
                candidates = unseenNetworkCandidates(mode);
                if (discovery.moreRemaining) CatalogWorkScheduler.scheduleNsfwDiscoveryContinuation(context);
            }

            Exception lastError = null;
            int maxCandidateAttempts = mode == CONTENT_ADULT_ONLY
                    ? MAX_ADULT_CANDIDATE_ATTEMPTS
                    : MAX_GENERAL_CANDIDATE_ATTEMPTS;
            int attempts = Math.min(maxCandidateAttempts, candidates.size());
            for (int attempt = 0; attempt < attempts; attempt++) {
                ArtEntry candidate = candidates.get(attempt);
                try {
                    AppLogger.log(context, "only-new", "start", candidate.qid + " | mode=" + mode);
                    ArtEntry downloaded = downloadArtwork(candidate, mode == CONTENT_ADULT_ONLY);
                    if (!matchesContentMode(downloaded, mode) || isUnwanted(downloaded)) {
                        deleteFileQuietly(downloaded.localPath);
                        continue;
                    }
                    downloaded = activateDownloadedArtwork(downloaded, true);
                    if (downloaded == null) continue;
                    enforceCacheLimit();
                    maybeScheduleCatalogPrefetch(mode);
                    AppLogger.log(context, "only-new", "ok",
                            downloaded.qid + " | " + (System.currentTimeMillis() - start) + " ms");
                    return downloaded;
                } catch (Exception e) {
                    lastError = e;
                    AppLogger.log(context, "only-new", "skip",
                            candidate.qid + " | " + friendlyMessage(e));
                    if (isImageUnavailableError(e)) {
                        markImageUnavailable(candidate);
                        continue;
                    }
                    if (isRateLimit(e) || isConnectionFailure(e)) break;
                }
            }

            ArtEntry cachedFallback = activateCachedArtwork("only-new-fallback", false);
            if (cachedFallback != null) {
                maybeScheduleCatalogPrefetch(mode);
                return cachedFallback;
            }

            String message;
            if (candidates.isEmpty() && mode == CONTENT_ADULT_ONLY) {
                CatalogWorkScheduler.scheduleNsfwDiscovery(context, false);
                message = I18n.t(context,
                        "В локальном каталоге категории «Обнажённая натура» пока нет другой доступной картины",
                        "There is no other available artwork in the local Nude art catalog yet");
            } else if (candidates.isEmpty()) {
                message = I18n.t(context,
                        "В локальном каталоге этой категории пока нет другой доступной картины",
                        "There is no other available artwork in the local catalog for this category yet");
            } else {
                message = lastError == null
                        ? I18n.t(context, "Не удалось загрузить новую картину", "Could not download a new artwork")
                        : friendlyMessage(lastError);
            }
            AppLogger.log(context, "only-new", "error", message);
            if (lastError instanceof JSONException) throw (JSONException) lastError;
            throw new IOException(message);
        }
    }

    /**
     * Кандидаты для сетевой части режима «только новые». Наличие картины в кэше
     * не считается показом: такие записи обрабатываются раньше отдельным методом.
     * Здесь остаются только ещё не показанные и ещё не загруженные произведения.
     */
    private List<ArtEntry> unseenNetworkCandidates(int mode) throws IOException, JSONException {
        synchronized (DATA_LOCK) {
            List<ArtEntry> catalog = getBundledCatalogEntries();
            Set<String> disliked = blockingIdentitySet(readEntries(KEY_DISLIKES));
            Set<String> unavailable = getTemporarilyUnavailableIdentities();
            List<ArtEntry> history = readEntries(KEY_HISTORY);
            ArtEntry current = readCurrentWithoutScheduling();
            List<ArtEntry> cached = readEntries(KEY_CACHE_INDEX);
            Set<String> excluded = shownIdentityKeys(history, current, cached);
            for (ArtEntry entry : cached) {
                if (hasUsableLocalImage(entry)) excluded.addAll(identityKeys(entry, false));
            }
            Set<String> unique = new HashSet<>();
            List<ArtEntry> fresh = new ArrayList<>();
            for (ArtEntry entry : catalog) {
                String identity = entry.canonicalKey();
                if (!unique.add(identity) || isBlockedBy(disliked, entry) || unavailable.contains(identity)) continue;
                if (!Collections.disjoint(excluded, identityKeys(entry, false))) continue;
                if (mode == CONTENT_ADULT_ONLY && !isVerifiedAdult(entry)) continue;
                if (!matchesContentMode(entry, mode) || isUnwanted(entry)) continue;
                fresh.add(entry);
            }
            return diverseCandidates(fresh, history, current);
        }
    }

    /** Единая точка выбора следующей картины для ручного и автоматического обновления. */
    public ArtEntry fetchNextArtwork() throws IOException, JSONException {
        try {
            return isOnlyNewMode() ? fetchNextUnseenArtwork() : fetchNextArtworkAllowRepeats();
        } catch (IOException | JSONException failure) {
            ArtEntry cached = activateCachedArtwork("selection-error", false);
            if (cached != null) return cached;
            throw failure;
        }
    }

    /**
     * Резервная смена для планового обновления. Использует только уже скачанные
     * файлы, соблюдает текущий режим, исключает текущую и дизлайкнутые картины.
     */
    public ArtEntry activateCachedFallbackForAutomaticUpdate() throws JSONException {
        return activateCachedArtwork("automatic-cache-fallback", false);
    }

    private ArtEntry fetchNextArtworkAllowRepeats() throws IOException, JSONException {
        int mode = getContentMode();
        Exception catalogError = null;
        if (!hasUsableCatalogForMode(mode)) {
            try {
                initializeStorageInBackground();
            } catch (Exception e) {
                catalogError = e;
                AppLogger.log(context, "catalog-init", "error", friendlyMessage(e));
            }
        } else {
            // Проверка полного комплекта выполняется отдельно и никогда не должна
            // блокировать кнопку «Новая».
            CatalogWorkScheduler.ensureInitialized(context);
        }

        if (!hasUsableCatalogForMode(mode)) {
            ArtEntry cached = activateCachedArtwork("catalog-unavailable", false);
            if (cached != null) return cached;
            throw new IOException(I18n.t(context, "Локальный каталог недоступен", "The local catalog is unavailable"), catalogError);
        }

        long start = System.currentTimeMillis();
        synchronized (NETWORK_LOCK) {
            // Кнопка «Новая» никогда не ждёт сеть, пока есть другая
            // подходящая картина в локальном кэше. Пополнение запускается
            // отдельно через WorkManager после мгновенного переключения.
            ArtEntry cachedFirst = activateCachedArtwork("cache-first", false);
            if (cachedFirst != null) {
                maybeScheduleCatalogPrefetch(mode);
                return cachedFirst;
            }

            prefs.edit().putLong(KEY_LAST_FETCH, System.currentTimeMillis()).apply();

            if (!isDownloadNetworkAllowed()) {
                ArtEntry cached = activateCachedArtwork("network-policy", false);
                if (cached != null) return cached;
                if (isWifiOnly() && hasNetwork()) throw new IOException(I18n.t(context, "Разрешена загрузка только по Wi-Fi", "Downloads are allowed over Wi-Fi only"));
                throw new IOException(I18n.t(context, "Нет подключения к интернету", "No internet connection"));
            }

            Exception lastError = null;
            int maxCandidateAttempts = mode == CONTENT_ADULT_ONLY
                    ? MAX_ADULT_CANDIDATE_ATTEMPTS
                    : MAX_GENERAL_CANDIDATE_ATTEMPTS;
            for (int attempt = 0; attempt < maxCandidateAttempts; attempt++) {
                ArtEntry candidate;
                try {
                    candidate = nextCatalogCandidate();
                } catch (Exception e) {
                    lastError = e;
                    if (mode == CONTENT_ADULT_ONLY && isAdultQueueExhaustedError(e)) break;
                    break;
                }
                if (candidate == null) break;

                try {
                    AppLogger.log(context, "candidate", "start", candidate.qid + " | mode=" + mode);
                    ArtEntry downloaded = findReusableLocalEntry(candidate);
                    if (downloaded != null && needsWikipediaDescription(downloaded)) {
                        downloaded = resolveWikipediaMetadata(downloaded, mode == CONTENT_ADULT_ONLY);
                    }
                    if (downloaded == null) downloaded = downloadArtwork(candidate, mode == CONTENT_ADULT_ONLY);
                    if (!matchesContentMode(downloaded, getContentMode()) || isUnwanted(downloaded)) {
                        deleteFileQuietly(downloaded.localPath);
                        continue;
                    }
                    downloaded = activateDownloadedArtwork(downloaded, false);
                    if (downloaded == null) continue;
                    enforceCacheLimit();
                    maybeScheduleCatalogPrefetch(mode);
                    AppLogger.log(context, "next", "ok", downloaded.qid + " | " + (System.currentTimeMillis() - start) + " ms");
                    return downloaded;
                } catch (Exception e) {
                    lastError = e;
                    AppLogger.log(context, "candidate", "skip", candidate.qid + " | " + friendlyMessage(e));
                    if (isImageUnavailableError(e)) {
                        // Запись помечается один раз и текущая очередь продолжает
                        // двигаться дальше без дорогого перемешивания после каждого отказа.
                        markImageUnavailable(candidate);
                        continue;
                    }
                    if (isRateLimit(e) || isConnectionFailure(e)) break;
                }
            }

            String message;
            if (mode == CONTENT_ADULT_ONLY && isAdultQueueExhaustedError(lastError)) {
                message = I18n.t(context, "Новых доступных произведений пока нет", "No new available artworks were found");
            } else if (lastError == null || isImageUnavailableError(lastError)) {
                message = I18n.t(context, "Не удалось загрузить новое произведение. Повторите обновление", "Could not load a new artwork. Try updating again");
            } else {
                message = friendlyMessage(lastError);
            }
            AppLogger.log(context, "next", "error", message);
            // Любая ошибка каталога или сети не должна оставлять экран на той же
            // картине, когда в галерее уже есть другие исправные файлы.
            ArtEntry cached = activateCachedArtwork("operation-error", false);
            if (cached != null) return cached;
            if (lastError instanceof JSONException) throw (JSONException) lastError;
            throw new IOException(message);
        }
    }

    public ArtEntry goPrevious() throws IOException, JSONException {
        return navigateHistory(-1);
    }

    public ArtEntry goForward() throws IOException, JSONException {
        return navigateHistory(1);
    }

    private ArtEntry navigateHistory(int delta) throws IOException, JSONException {
        synchronized (NETWORK_LOCK) {
            int targetIndex;
            ArtEntry target;
            synchronized (DATA_LOCK) {
                List<ArtEntry> history = readEntries(KEY_HISTORY);
                int index = prefs.getInt(KEY_INDEX, -1);
                targetIndex = index + delta;
                if (history.isEmpty() || targetIndex < 0 || targetIndex >= history.size()) return getCurrent();
                target = history.get(targetIndex);
            }
            ArtEntry ready = ensureLocalImage(target).markedShown();
            synchronized (DATA_LOCK) {
                List<ArtEntry> history = readEntries(KEY_HISTORY);
                if (targetIndex < 0 || targetIndex >= history.size()) return getCurrent();
                history.set(targetIndex, ready);
                writeEntries(KEY_HISTORY, history);
                updateStatsLocked(history);
                prefs.edit().putInt(KEY_INDEX, targetIndex)
                        .putString(KEY_CURRENT, ready.toJson().toString()).apply();
            }
            return ready;
        }
    }

    public ArtEntry installOnWidget(String qid) throws IOException, JSONException {
        synchronized (NETWORK_LOCK) {
            ArtEntry found = findEntry(qid);
            if (found == null) throw new IOException(I18n.t(context, "Произведение не найдено", "Artwork not found"));
            found = ensureLocalImage(found).markedShown();
            appendHistory(found);
            enforceCacheLimit();
            return found;
        }
    }

    public ArtEntry dislikeCurrentAndFetchNext() throws IOException, JSONException {
        ArtEntry current = getCurrent();
        if (current == null) return fetchNextArtwork();
        addDislikeRecord(current);
        ArtEntry next = fetchNextArtwork();
        if (next != null && !next.sameArtwork(current)) {
            synchronized (DATA_LOCK) {
                deleteFileQuietly(current.localPath);
                clearLocalPathInHistory(current.qid);
            }
        }
        return next;
    }

    public boolean toggleFavorite(ArtEntry entry) {
        if (entry == null) return false;
        synchronized (DATA_LOCK) {
            try {
                List<ArtEntry> list = readEntries(KEY_FAVORITES);
                int idx = indexOfEquivalent(list, entry);
                boolean nowFavorite;
                if (idx >= 0) {
                    list.remove(idx);
                    nowFavorite = false;
                } else {
                    list.add(entry);
                    nowFavorite = true;
                    List<ArtEntry> dislikes = readEntries(KEY_DISLIKES);
                    int dislikedIndex = indexOfEquivalent(dislikes, entry);
                    if (dislikedIndex >= 0) {
                        dislikes.remove(dislikedIndex);
                        writeEntries(KEY_DISLIKES, dislikes);
                        clearModeQueuesLocked();
                    }
                }
                writeEntries(KEY_FAVORITES, list);
                return nowFavorite;
            } catch (Exception e) {
                AppLogger.log(context, "favorite", "error", e.getMessage());
                return false;
            }
        }
    }

    public void setDisliked(ArtEntry entry, boolean disliked) {
        if (entry == null) return;
        synchronized (DATA_LOCK) {
            try {
                List<ArtEntry> list = readEntries(KEY_DISLIKES);
                int idx = indexOfEquivalent(list, entry);
                if (disliked && idx < 0) {
                    list.add(entry.withLocalPath(""));
                    List<ArtEntry> favorites = readEntries(KEY_FAVORITES);
                    int favoriteIndex = indexOfEquivalent(favorites, entry);
                    if (favoriteIndex >= 0) {
                        favorites.remove(favoriteIndex);
                        writeEntries(KEY_FAVORITES, favorites);
                    }
                } else if (!disliked && idx >= 0) {
                    list.remove(idx);
                    clearModeQueuesLocked();
                }
                writeEntries(KEY_DISLIKES, list);
                if (disliked) {
                    ArtEntry current = getCurrent();
                    if (current == null || !current.sameArtwork(entry)) {
                        deleteFileQuietly(entry.localPath);
                        clearLocalPathInHistory(entry.qid);
                    }
                    removeFromQueue(entry.qid);
                }
            } catch (Exception e) {
                AppLogger.log(context, "dislike", "error", e.getMessage());
            }
        }
    }

    private void addDislikeRecord(ArtEntry entry) {
        synchronized (DATA_LOCK) {
            try {
                List<ArtEntry> list = readEntries(KEY_DISLIKES);
                if (indexOfEquivalent(list, entry) < 0) {
                    list.add(entry.withLocalPath(""));
                    writeEntries(KEY_DISLIKES, list);
                }
                List<ArtEntry> favorites = readEntries(KEY_FAVORITES);
                int favoriteIndex = indexOfEquivalent(favorites, entry);
                if (favoriteIndex >= 0) {
                    favorites.remove(favoriteIndex);
                    writeEntries(KEY_FAVORITES, favorites);
                }
                removeFromQueue(entry.qid);
            } catch (Exception e) {
                AppLogger.log(context, "dislike", "error", e.getMessage());
            }
        }
    }

    public boolean isFavorite(ArtEntry entry) {
        if (entry == null) return false;
        synchronized (DATA_LOCK) {
            try {
                return indexOfEquivalent(readEntries(KEY_FAVORITES), entry) >= 0;
            } catch (Exception e) { return false; }
        }
    }

    public boolean isFavorite(String qid) {
        return isFavorite(findEntry(qid));
    }

    public boolean isDisliked(ArtEntry entry) {
        if (entry == null) return false;
        synchronized (DATA_LOCK) {
            try {
                return indexOfEquivalent(readEntries(KEY_DISLIKES), entry) >= 0;
            } catch (Exception e) { return false; }
        }
    }

    public boolean isDisliked(String qid) {
        return isDisliked(findEntry(qid));
    }

    public List<ArtEntry> getCachedEntries() {
        synchronized (DATA_LOCK) {
            try {
                List<ArtEntry> stored = readEntries(KEY_CACHE_INDEX);
                java.util.LinkedHashMap<String, ArtEntry> unique = new java.util.LinkedHashMap<>();
                boolean changed = false;

                // The cache index owns the stable gallery order. Reusing or showing an
                // artwork never removes and re-adds it at another position.
                for (ArtEntry entry : stored) {
                    if (!fileExists(entry.localPath) || isLegacyStarterEntry(entry)) {
                        changed = true;
                        continue;
                    }
                    String key = cacheIdentityKey(entry);
                    if (unique.containsKey(key)) {
                        changed = true;
                        continue;
                    }
                    unique.put(key, entry);
                }

                // Recover records that predate the dedicated index. They are appended
                // once with their original addedAt value and are not touched on later reads.
                for (String sourceKey : new String[]{KEY_HISTORY, KEY_FAVORITES}) {
                    for (ArtEntry entry : readEntries(sourceKey)) {
                        if (!fileExists(entry.localPath) || isLegacyStarterEntry(entry)) continue;
                        String key = cacheIdentityKey(entry);
                        if (!unique.containsKey(key)) {
                            unique.put(key, entry);
                            changed = true;
                        }
                    }
                }

                ArtEntry current = readCurrentWithoutScheduling();
                if (current != null && fileExists(current.localPath) && !isLegacyStarterEntry(current)
                        && !unique.containsKey(cacheIdentityKey(current))) {
                    unique.put(cacheIdentityKey(current), current);
                    changed = true;
                }

                List<ArtEntry> result = enrichEntriesForSearch(new ArrayList<>(unique.values()));
                if (changed || result.size() != stored.size()) writeEntries(KEY_CACHE_INDEX, result);
                prefs.edit().putInt(KEY_CACHE_COUNT, result.size()).apply();
                return result;
            } catch (Exception e) {
                AppLogger.log(context, "cache-index", "error", friendlyMessage(e));
                return new ArrayList<>();
            }
        }
    }

    private ArtEntry readCurrentWithoutScheduling() {
        try {
            String raw = prefs.getString(KEY_CURRENT, "");
            if (raw == null || raw.trim().isEmpty()) return null;
            ArtEntry entry = ArtEntry.fromJson(new JSONObject(raw));
            return isLegacyStarterEntry(entry) ? null : entry;
        } catch (Exception ignored) {
            return null;
        }
    }

    public List<ArtEntry> getFavoriteEntries() {
        synchronized (DATA_LOCK) {
            try { return enrichEntriesForSearch(readEntries(KEY_FAVORITES)); }
            catch (Exception e) { return new ArrayList<>(); }
        }
    }

    public List<ArtEntry> getDislikedEntries() {
        synchronized (DATA_LOCK) {
            try { return enrichEntriesForSearch(readEntries(KEY_DISLIKES)); }
            catch (Exception e) { return new ArrayList<>(); }
        }
    }

    private List<ArtEntry> enrichEntriesForSearch(List<ArtEntry> source) {
        if (source == null || source.isEmpty()) return source == null ? new ArrayList<>() : source;
        Map<String, ArtEntry> metadata = new HashMap<>();
        try {
            for (ArtEntry entry : getBundledCatalogEntries()) metadata.put(entry.qid, entry);
        } catch (Exception ignored) { }
        List<ArtEntry> result = new ArrayList<>(source.size());
        for (ArtEntry entry : source) {
            ArtEntry other = metadata.get(entry.qid);
            if (other == null) {
                result.add(entry);
                continue;
            }
            result.add(new ArtEntry(
                    entry.qid, entry.title, entry.artist, entry.description,
                    richer(entry.titleRu, other.titleRu), richer(entry.titleEn, other.titleEn),
                    richer(entry.artistRu, other.artistRu), richer(entry.artistEn, other.artistEn),
                    richer(entry.descriptionRu, other.descriptionRu), richer(entry.descriptionEn, other.descriptionEn),
                    joinAliasText(entry.searchAliases, other.searchAliases), entry.sourceLanguage,
                    entry.imageUrl, entry.originalImageUrl, entry.localPath, entry.sourceUrl,
                    entry.instanceLabel, entry.materialLabel, entry.genreLabel,
                    entry.addedAt, entry.lastShownAt, entry.showCount, entry.explicitContent));
        }
        return result;
    }


    /**
     * Пакетно дополняет уже сохранённые картины русскими/английскими labels,
     * aliases и именами авторов из Wikidata. Один вызов использует максимум
     * два сетевых запроса и продолжает с сохранённой позиции при следующем запуске.
     */
    public int refreshBilingualSearchMetadata(int maxEntries) {
        if (!isDownloadNetworkAllowed()) return 0;
        int limit = Math.max(1, Math.min(50, maxEntries));
        List<ArtEntry> cache;
        try {
            synchronized (DATA_LOCK) {
                cache = readEntries(KEY_CACHE_INDEX);
            }
        } catch (Exception e) {
            return 0;
        }
        if (cache.isEmpty()) {
            prefs.edit().putBoolean(KEY_BILINGUAL_INDEX_COMPLETE, true)
                    .putInt(KEY_BILINGUAL_INDEX_SIZE, 0).apply();
            return 0;
        }

        int indexedSize = prefs.getInt(KEY_BILINGUAL_INDEX_SIZE, -1);
        if (indexedSize != cache.size()) {
            prefs.edit().putBoolean(KEY_BILINGUAL_INDEX_COMPLETE, false)
                    .putInt(KEY_BILINGUAL_INDEX_CURSOR, 0).apply();
        }
        if (prefs.getBoolean(KEY_BILINGUAL_INDEX_COMPLETE, false)) return 0;

        int cursor = Math.max(0, prefs.getInt(KEY_BILINGUAL_INDEX_CURSOR, 0));
        if (cursor >= cache.size()) cursor = 0;
        LinkedHashMap<String, ArtEntry> selected = new LinkedHashMap<>();
        int scanned = 0;
        while (cursor + scanned < cache.size() && selected.size() < limit) {
            ArtEntry entry = cache.get(cursor + scanned);
            scanned++;
            if (entry == null || !isRealQid(entry.qid)) continue;
            selected.put(entry.qid.toUpperCase(Locale.ROOT), entry);
        }
        int nextCursor = cursor + Math.max(1, scanned);
        boolean complete = nextCursor >= cache.size();
        prefs.edit()
                .putInt(KEY_BILINGUAL_INDEX_CURSOR, complete ? 0 : nextCursor)
                .putBoolean(KEY_BILINGUAL_INDEX_COMPLETE, complete)
                .putInt(KEY_BILINGUAL_INDEX_SIZE, complete ? cache.size() : -1)
                .apply();
        if (selected.isEmpty()) return 0;

        Map<String, BilingualMetadata> metadata;
        try {
            metadata = fetchBilingualMetadataBatch(new ArrayList<>(selected.keySet()));
        } catch (Exception e) {
            // Текущую партию нужно повторить, если сеть/API временно недоступны.
            prefs.edit().putInt(KEY_BILINGUAL_INDEX_CURSOR, cursor)
                    .putBoolean(KEY_BILINGUAL_INDEX_COMPLETE, false).apply();
            AppLogger.log(context, "bilingual-index", "error", friendlyMessage(e));
            return 0;
        }
        if (metadata.isEmpty()) {
            prefs.edit().putInt(KEY_BILINGUAL_INDEX_CURSOR, cursor)
                    .putBoolean(KEY_BILINGUAL_INDEX_COMPLETE, false).apply();
            return 0;
        }

        synchronized (DATA_LOCK) {
            int changed = 0;
            try {
                for (String key : new String[]{KEY_CACHE_INDEX, KEY_HISTORY, KEY_FAVORITES, KEY_DISLIKES}) {
                    List<ArtEntry> list = readEntries(key);
                    boolean listChanged = false;
                    for (int i = 0; i < list.size(); i++) {
                        ArtEntry current = list.get(i);
                        BilingualMetadata item = metadata.get(safe(current.qid).toUpperCase(Locale.ROOT));
                        if (item == null) continue;
                        ArtEntry updated = applyBilingualMetadata(current, item);
                        if (!sameSearchMetadata(current, updated)) {
                            list.set(i, updated);
                            listChanged = true;
                            changed++;
                        }
                    }
                    if (listChanged) writeEntries(key, list);
                }
                ArtEntry current = readCurrentWithoutScheduling();
                if (current != null) {
                    BilingualMetadata item = metadata.get(safe(current.qid).toUpperCase(Locale.ROOT));
                    if (item != null) {
                        ArtEntry updated = applyBilingualMetadata(current, item);
                        if (!sameSearchMetadata(current, updated)) {
                            prefs.edit().putString(KEY_CURRENT, updated.toJson().toString()).apply();
                            changed++;
                        }
                    }
                }
                List<ArtEntry> dynamic = catalogStore.getAll();
                boolean dynamicChanged = false;
                for (int i = 0; i < dynamic.size(); i++) {
                    ArtEntry dynamicEntry = dynamic.get(i);
                    BilingualMetadata item = metadata.get(safe(dynamicEntry.qid).toUpperCase(Locale.ROOT));
                    if (item == null) continue;
                    ArtEntry updated = applyBilingualMetadata(dynamicEntry, item);
                    if (!sameSearchMetadata(dynamicEntry, updated)) {
                        dynamic.set(i, updated);
                        dynamicChanged = true;
                    }
                }
                if (dynamicChanged) catalogStore.replaceAll(dynamic);
                AppLogger.log(context, "bilingual-index", "batch",
                        "selected=" + selected.size() + ", changed=" + changed + ", complete=" + complete);
                return changed;
            } catch (Exception e) {
                prefs.edit().putInt(KEY_BILINGUAL_INDEX_CURSOR, cursor)
                        .putBoolean(KEY_BILINGUAL_INDEX_COMPLETE, false).apply();
                AppLogger.log(context, "bilingual-index", "persist-error", friendlyMessage(e));
                return 0;
            }
        }
    }

    public boolean isBilingualReindexComplete() {
        return prefs.getBoolean(KEY_BILINGUAL_INDEX_COMPLETE, false)
                && prefs.getInt(KEY_BILINGUAL_INDEX_SIZE, -1) == getCachedCountFast();
    }

    private Map<String, BilingualMetadata> fetchBilingualMetadataBatch(List<String> qids)
            throws IOException, JSONException {
        Map<String, BilingualMetadata> out = new HashMap<>();
        if (qids == null || qids.isEmpty()) return out;
        String ids = android.text.TextUtils.join("|", qids);
        String url = "https://www.wikidata.org/w/api.php?action=wbgetentities&format=json"
                + "&props=labels%7Caliases%7Csitelinks%7Cclaims&languages=ru%7Cen"
                + "&ids=" + urlEncode(ids);
        JSONObject root = readJson(url, false);
        JSONObject entities = root.optJSONObject("entities");
        if (entities == null) return out;
        LinkedHashSet<String> artistQids = new LinkedHashSet<>();
        for (String qid : qids) {
            JSONObject entity = entities.optJSONObject(qid);
            if (entity == null || entity.optBoolean("missing", false)) continue;
            BilingualMetadata item = new BilingualMetadata();
            JSONObject labels = entity.optJSONObject("labels");
            JSONObject aliases = entity.optJSONObject("aliases");
            JSONObject sitelinks = entity.optJSONObject("sitelinks");
            item.titleRu = entityLanguageValue(sitelinks, "ruwiki", "title",
                    entityLanguageValue(labels, "ru", "value", ""));
            item.titleEn = entityLanguageValue(sitelinks, "enwiki", "title",
                    entityLanguageValue(labels, "en", "value", ""));
            item.aliases = collectEntityAliases(aliases);
            item.artistQid = firstEntityClaimId(entity, "P170");
            if (!item.artistQid.isEmpty()) artistQids.add(item.artistQid);
            out.put(qid, item);
        }
        if (!artistQids.isEmpty()) {
            String artistIds = android.text.TextUtils.join("|", new ArrayList<>(artistQids));
            String artistUrl = "https://www.wikidata.org/w/api.php?action=wbgetentities&format=json"
                    + "&props=labels%7Caliases&languages=ru%7Cen"
                    + "&ids=" + urlEncode(artistIds);
            JSONObject artistRoot = readJson(artistUrl, false);
            JSONObject artistEntities = artistRoot.optJSONObject("entities");
            if (artistEntities != null) {
                for (BilingualMetadata item : out.values()) {
                    if (item.artistQid.isEmpty()) continue;
                    JSONObject entity = artistEntities.optJSONObject(item.artistQid);
                    if (entity == null) continue;
                    JSONObject labels = entity.optJSONObject("labels");
                    item.artistRu = entityLanguageValue(labels, "ru", "value", "");
                    item.artistEn = entityLanguageValue(labels, "en", "value", "");
                    item.aliases = joinAliasText(item.aliases,
                            collectEntityAliases(entity.optJSONObject("aliases")));
                }
            }
        }
        return out;
    }

    private String entityLanguageValue(JSONObject parent, String key, String property, String fallback) {
        if (parent == null) return fallback;
        JSONObject value = parent.optJSONObject(key);
        if (value == null) return fallback;
        String expectedLanguage = key.startsWith("ru") ? "ru" : (key.startsWith("en") ? "en" : "");
        String actualLanguage = value.optString("language", "").trim();
        if (!expectedLanguage.isEmpty() && !actualLanguage.isEmpty()
                && !expectedLanguage.equalsIgnoreCase(actualLanguage)) return fallback;
        String text = value.optString(property, "").trim();
        return text.isEmpty() ? fallback : text;
    }

    private String collectEntityAliases(JSONObject aliases) {
        if (aliases == null) return "";
        LinkedHashSet<String> values = new LinkedHashSet<>();
        for (String language : new String[]{"ru", "en"}) {
            JSONArray rows = aliases.optJSONArray(language);
            if (rows == null) continue;
            for (int i = 0; i < rows.length(); i++) {
                JSONObject row = rows.optJSONObject(i);
                String actualLanguage = row == null ? "" : row.optString("language", "").trim();
                if (!actualLanguage.isEmpty() && !language.equalsIgnoreCase(actualLanguage)) continue;
                String value = row == null ? "" : row.optString("value", "").trim();
                if (!value.isEmpty()) values.add(value);
            }
        }
        return android.text.TextUtils.join(" | ", new ArrayList<>(values));
    }

    private String firstEntityClaimId(JSONObject entity, String property) {
        JSONObject claims = entity == null ? null : entity.optJSONObject("claims");
        JSONArray rows = claims == null ? null : claims.optJSONArray(property);
        JSONObject row = rows == null || rows.length() == 0 ? null : rows.optJSONObject(0);
        JSONObject mainsnak = row == null ? null : row.optJSONObject("mainsnak");
        JSONObject datavalue = mainsnak == null ? null : mainsnak.optJSONObject("datavalue");
        JSONObject value = datavalue == null ? null : datavalue.optJSONObject("value");
        String id = value == null ? "" : value.optString("id", "").trim();
        return id.matches("Q\\d+") ? id : "";
    }

    private ArtEntry applyBilingualMetadata(ArtEntry entry, BilingualMetadata item) {
        String titleRu = safe(item.titleRu).isEmpty() ? entry.titleRu : item.titleRu;
        String titleEn = safe(item.titleEn).isEmpty() ? entry.titleEn : item.titleEn;
        String artistRu = safe(item.artistRu).isEmpty() ? entry.artistRu : item.artistRu;
        String artistEn = safe(item.artistEn).isEmpty() ? entry.artistEn : item.artistEn;
        String aliases = joinAliasText(entry.searchAliases, item.aliases,
                titleRu, titleEn, artistRu, artistEn);
        return new ArtEntry(entry.qid, entry.title, entry.artist, entry.description,
                titleRu, titleEn, artistRu, artistEn,
                entry.descriptionRu, entry.descriptionEn, aliases, entry.sourceLanguage,
                entry.imageUrl, entry.originalImageUrl, entry.localPath, entry.sourceUrl,
                entry.instanceLabel, entry.materialLabel, entry.genreLabel,
                entry.addedAt, entry.lastShownAt, entry.showCount, entry.explicitContent);
    }

    private boolean sameSearchMetadata(ArtEntry a, ArtEntry b) {
        return safe(a.titleRu).equals(safe(b.titleRu))
                && safe(a.titleEn).equals(safe(b.titleEn))
                && safe(a.artistRu).equals(safe(b.artistRu))
                && safe(a.artistEn).equals(safe(b.artistEn))
                && safe(a.searchAliases).equals(safe(b.searchAliases));
    }

    private String joinAliasText(String... values) {
        LinkedHashSet<String> unique = new LinkedHashSet<>();
        if (values != null) {
            for (String value : values) {
                if (value == null) continue;
                for (String part : value.split("[\\n\\r|;]+")) {
                    String cleaned = part.trim();
                    if (!cleaned.isEmpty()) unique.add(cleaned);
                }
            }
        }
        return android.text.TextUtils.join(" | ", new ArrayList<>(unique));
    }

    private static final class BilingualMetadata {
        String titleRu = "";
        String titleEn = "";
        String artistRu = "";
        String artistEn = "";
        String artistQid = "";
        String aliases = "";
    }

    public List<ArtEntry> getHistoryEntries() {
        synchronized (DATA_LOCK) {
            try { return readEntries(KEY_HISTORY); }
            catch (Exception e) { return new ArrayList<>(); }
        }
    }

    public ArtEntry findEntry(String qid) {
        if (qid == null || qid.isEmpty()) return null;
        synchronized (DATA_LOCK) {
            try {
                for (String key : new String[]{KEY_CACHE_INDEX, KEY_HISTORY, KEY_FAVORITES, KEY_DISLIKES}) {
                    List<ArtEntry> list = readEntries(key);
                    int idx = indexOf(list, qid);
                    if (idx >= 0) return list.get(idx);
                }
                for (ArtEntry entry : getBundledCatalogEntries()) {
                    if (qid.equals(entry.qid)) return entry;
                }
                return catalogStore.getByQid(qid);
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    public int getCacheCount() {
        return getCachedEntries().size();
    }

    public static final class CacheStats {
        public final int files;
        public final long bytes;
        public final int history;

        CacheStats(int files, long bytes, int history) {
            this.files = files;
            this.bytes = bytes;
            this.history = history;
        }
    }

    /** Heavy file scanning is intentionally isolated for a background executor. */
    public CacheStats collectCacheStats() {
        List<ArtEntry> cached = getCachedEntries();
        long total = 0L;
        for (ArtEntry entry : cached) {
            try { total += new File(entry.localPath).length(); }
            catch (Exception ignored) { }
        }
        return new CacheStats(cached.size(), total, getHistoryCount());
    }

    public int getCachedCountFast() {
        int stored = prefs.getInt(KEY_CACHE_COUNT, -1);
        return stored >= 0 ? stored : getCacheCount();
    }

    public long getCacheSizeBytes() {
        long total = 0L;
        for (ArtEntry e : getCachedEntries()) {
            try { total += new File(e.localPath).length(); } catch (Exception ignored) { }
        }
        return total;
    }

    public int getGalleryCacheLimitStep() {
        return Math.max(0, Math.min(GALLERY_CACHE_LIMIT_MAX_STEP,
                prefs.getInt(KEY_GALLERY_CACHE_LIMIT_STEP, DEFAULT_GALLERY_CACHE_STEP)));
    }

    public long getGalleryCacheLimitBytes() {
        int step = getGalleryCacheLimitStep();
        if (step >= GALLERY_CACHE_INFINITY_STEP) return -1L;
        return step * (long) GALLERY_CACHE_STEP_MB * 1024L * 1024L;
    }

    public void setGalleryCacheLimitStep(int step) {
        int value = Math.max(0, Math.min(GALLERY_CACHE_LIMIT_MAX_STEP, step));
        prefs.edit().putInt(KEY_GALLERY_CACHE_LIMIT_STEP, value).commit();
        try { enforceCacheLimit(); }
        catch (Exception e) { AppLogger.log(context, "cache-limit", "error", friendlyMessage(e)); }
    }

    public String galleryCacheLimitLabel() {
        int step = getGalleryCacheLimitStep();
        if (step >= GALLERY_CACHE_INFINITY_STEP) return "∞";
        if (step == 0) return I18n.t(context, "0 ГБ", "0 GB");
        float gb = step * GALLERY_CACHE_STEP_MB / 1000f;
        return String.format(Locale.getDefault(), I18n.t(context, "%.1f ГБ", "%.1f GB"), gb);
    }

    public boolean isWifiOnly() {
        return prefs.getBoolean(KEY_WIFI_ONLY, false);
    }

    public boolean isOnlyNewMode() {
        return prefs.getBoolean(KEY_ONLY_NEW_MODE, false);
    }

    public void setOnlyNewMode(boolean value) {
        synchronized (DATA_LOCK) {
            // A saved category queue may contain only previously unseen IDs.
            if (!value && isOnlyNewMode()) clearModeQueuesLocked();
            prefs.edit().putBoolean(KEY_ONLY_NEW_MODE, value).commit();
        }
    }

    public void setWifiOnly(boolean value) {
        prefs.edit().putBoolean(KEY_WIFI_ONLY, value).apply();
        CatalogWorkScheduler.ensureInitialized(context);
    }

    public boolean isDownloadNetworkAllowed() {
        // ConnectivityManager может кратковременно вернуть null после пробуждения
        // устройства или показать VPN как активную сеть. Без режима «Только Wi-Fi»
        // не блокируем запрос заранее: реальную доступность проверит сам HTTP-запрос.
        return !isWifiOnly() || isWifiConnected();
    }

    public void onDynamicNsfwCatalogUpdated(int added, String status) {
        refreshCatalogCounters();
        synchronized (DATA_LOCK) {
            try {
                reclassifyKnownExplicitEntriesLocked();
                refreshKnownCatalogMetadataLocked();
                if (added > 0) clearModeQueuesLocked();
            } catch (Exception ignored) { }
        }
        if (status != null && !status.trim().isEmpty()) {
            setCatalogPartStatus(true, status.trim());
            setCatalogUpdateStatus(status.trim());
        }
    }

    private void reclassifyKnownExplicitEntriesLocked() throws Exception {
        Set<String> explicit = new HashSet<>();
        for (ArtEntry entry : getBundledCatalogEntries()) {
            if (entry.explicitContent) explicit.add(entry.canonicalKey());
        }
        for (String key : new String[]{KEY_HISTORY, KEY_CACHE_INDEX, KEY_FAVORITES, KEY_DISLIKES}) {
            List<ArtEntry> list = readEntries(key);
            boolean changed = false;
            for (int i = 0; i < list.size(); i++) {
                ArtEntry entry = list.get(i);
                if (!entry.explicitContent && explicit.contains(entry.canonicalKey())) {
                    list.set(i, copyWithExplicit(entry, true,
                            appendGenreMarker(entry.genreLabel, "dynamic-nsfw")));
                    changed = true;
                }
            }
            if (changed) writeEntries(key, list);
        }
        ArtEntry current = readCurrentWithoutScheduling();
        if (current != null && !current.explicitContent && explicit.contains(current.canonicalKey())) {
            ArtEntry updated = copyWithExplicit(current, true,
                    appendGenreMarker(current.genreLabel, "dynamic-nsfw"));
            prefs.edit().putString(KEY_CURRENT, updated.toJson().toString()).apply();
        }
    }

    private void refreshKnownCatalogMetadataLocked() throws Exception {
        List<ArtEntry> catalog = catalogStore.getAll();
        if (catalog.isEmpty()) return;
        Map<String, ArtEntry> byQid = new HashMap<>();
        Map<String, ArtEntry> bySource = new HashMap<>();
        for (ArtEntry entry : catalog) {
            if (entry == null) continue;
            if (!safe(entry.qid).isEmpty()) byQid.put(entry.qid, entry);
            if (!safe(entry.sourceUrl).isEmpty()) bySource.put(normalizeSourceKey(entry.sourceUrl), entry);
        }
        for (String key : new String[]{KEY_HISTORY, KEY_CACHE_INDEX, KEY_FAVORITES, KEY_DISLIKES}) {
            List<ArtEntry> list = readEntries(key);
            boolean changed = false;
            for (int i = 0; i < list.size(); i++) {
                ArtEntry current = list.get(i);
                ArtEntry metadata = findCatalogMetadata(current, byQid, bySource);
                ArtEntry updated = applyCatalogMetadata(current, metadata);
                if (updated != current) {
                    list.set(i, updated);
                    changed = true;
                }
            }
            if (changed) writeEntries(key, list);
        }
        ArtEntry current = readCurrentWithoutScheduling();
        ArtEntry metadata = findCatalogMetadata(current, byQid, bySource);
        ArtEntry updated = applyCatalogMetadata(current, metadata);
        if (updated != current && updated != null) {
            prefs.edit().putString(KEY_CURRENT, updated.toJson().toString()).apply();
        }
    }

    private ArtEntry findCatalogMetadata(ArtEntry current, Map<String, ArtEntry> byQid,
                                         Map<String, ArtEntry> bySource) {
        if (current == null) return null;
        ArtEntry metadata = byQid.get(current.qid);
        if (metadata != null) return metadata;
        String source = normalizeSourceKey(current.sourceUrl);
        return source.isEmpty() ? null : bySource.get(source);
    }

    private ArtEntry applyCatalogMetadata(ArtEntry current, ArtEntry metadata) {
        if (current == null || metadata == null) return current;
        String cleanTitle = ArtEntry.titleForWidget(metadata.title);
        String nextTitle = cleanTitle.isEmpty() ? current.title : cleanTitle;
        // Структурированный автор из актуального каталога имеет приоритет над
        // ранее сохранённым фрагментом вступительного предложения.
        String nextArtist = !ArtEntry.isUnknownArtist(metadata.artist)
                ? metadata.artist : current.artist;
        String nextTitleRu = current.titleRu;
        String nextTitleEn = current.titleEn;
        String nextArtistRu = current.artistRu;
        String nextArtistEn = current.artistEn;
        if (LanguageManager.RU.equals(metadata.sourceLanguage)) {
            if (!cleanTitle.isEmpty()) nextTitleRu = cleanTitle;
            if (!ArtEntry.isUnknownArtist(metadata.artist)) nextArtistRu = metadata.artist;
        } else if (LanguageManager.EN.equals(metadata.sourceLanguage)) {
            if (!cleanTitle.isEmpty()) nextTitleEn = cleanTitle;
            if (!ArtEntry.isUnknownArtist(metadata.artist)) nextArtistEn = metadata.artist;
        }
        boolean changed = !nextTitle.equals(current.title)
                || !nextArtist.equals(current.artist)
                || !nextTitleRu.equals(current.titleRu)
                || !nextTitleEn.equals(current.titleEn)
                || !nextArtistRu.equals(current.artistRu)
                || !nextArtistEn.equals(current.artistEn);
        if (!changed) return current;
        return new ArtEntry(current.qid, nextTitle, nextArtist, current.description,
                nextTitleRu, nextTitleEn, nextArtistRu, nextArtistEn,
                current.descriptionRu, current.descriptionEn,
                joinAliasText(current.searchAliases, metadata.searchAliases), current.sourceLanguage,
                current.imageUrl, current.originalImageUrl, current.localPath, current.sourceUrl,
                current.instanceLabel, current.materialLabel, current.genreLabel,
                current.addedAt, current.lastShownAt, current.showCount, current.explicitContent);
    }

    private String normalizeSourceKey(String value) {
        String source = safe(value).trim().toLowerCase(Locale.ROOT);
        int hash = source.indexOf('#');
        if (hash >= 0) source = source.substring(0, hash);
        return source.replace("http://", "https://").replace("_", " ");
    }

    /** Перезаписывает старые записи через строгий конструктор ArtEntry. */
    private void repairLocalizedMetadataV1431() {
        synchronized (DATA_LOCK) {
            try {
                for (String key : new String[]{KEY_CACHE_INDEX, KEY_HISTORY, KEY_FAVORITES, KEY_DISLIKES}) {
                    List<ArtEntry> list = readEntries(key);
                    writeEntries(key, list);
                }
                ArtEntry current = readCurrentWithoutScheduling();
                if (current != null) {
                    prefs.edit().putString(KEY_CURRENT, current.toJson().toString()).apply();
                }
                List<ArtEntry> dynamic = catalogStore.getAll();
                if (!dynamic.isEmpty()) catalogStore.replaceAll(dynamic);
                AppLogger.log(context, "language-repair", "success", "localized fields sanitized");
            } catch (Exception e) {
                AppLogger.log(context, "language-repair", "error", friendlyMessage(e));
            }
        }
    }

    public String getCatalogUpdateStatus() {
        String summary = prefs.getString(KEY_CATALOG_UPDATE_STATUS, "не запускался");
        String general = prefs.getString(KEY_CATALOG_GENERAL_STATUS, "не запускался");
        String adult = prefs.getString(KEY_CATALOG_ADULT_STATUS, "не запускался");
        return summary + "\nФильтр: " + general + "\nОбнажённая натура: " + adult;
    }

    public void setCatalogUpdateStatus(String status) {
        prefs.edit().putString(KEY_CATALOG_UPDATE_STATUS, status == null ? "" : status)
                .putLong(KEY_CATALOG_UPDATE_AT, System.currentTimeMillis()).apply();
    }

    public void setCatalogPartStatus(boolean adult, String status) {
        prefs.edit().putString(adult ? KEY_CATALOG_ADULT_STATUS : KEY_CATALOG_GENERAL_STATUS,
                        status == null ? "" : status)
                .putLong(KEY_CATALOG_UPDATE_AT, System.currentTimeMillis()).apply();
    }

    public String getManualPrefetchStatus() {
        return prefs.getString(KEY_MANUAL_PREFETCH_STATUS, "Ручное пополнение ещё не запускалось");
    }

    public void setManualPrefetchStatus(String status) {
        prefs.edit().putString(KEY_MANUAL_PREFETCH_STATUS,
                status == null || status.trim().isEmpty() ? "Статус недоступен" : status.trim()).apply();
    }

    public int getCatalogCount() {
        try { return getBundledCatalogEntries().size(); }
        catch (Exception e) {
            return PreloadedCatalogImporter.count(context, false)
                    + PreloadedCatalogImporter.count(context, true);
        }
    }

    /** Проверяет доступность встроенных файлов каталога без сетевого обновления. */
    public String updateCatalogNow() throws IOException, JSONException {
        String general = updateCatalogPart(false);
        String adult = updateCatalogPart(true);
        return general + "; " + adult;
    }

    public String updateCatalogPart(boolean adult) throws IOException, JSONException {
        try { initializeStorageInBackground(); }
        catch (JSONException | IOException e) { throw e; }
        catch (Exception e) { throw new IOException(I18n.t(context, "Не удалось проверить каталог", "Could not verify the catalog"), e); }
        String dynamicStatus = "";
        if (adult && isDownloadNetworkAllowed()) {
            WikipediaNsfwCatalogUpdater.UpdateResult result =
                    new WikipediaNsfwCatalogUpdater(context).updateBatch(60, true);
            onDynamicNsfwCatalogUpdated(result.added, result.status);
            dynamicStatus = result.status;
        }
        refreshCatalogCounters();
        int count = adult ? prefs.getInt(KEY_NSFW_CATALOG_COUNT, 0)
                : prefs.getInt(KEY_FILTER_CATALOG_COUNT, 0);
        String result;
        if (adult && !dynamicStatus.isEmpty()) {
            result = dynamicStatus;
        } else {
            result = (adult ? "Локальный каталог «Обнажённая натура»" : "Локальный каталог «Фильтр»")
                    + ": " + count + " записей";
        }
        setCatalogPartStatus(adult, "локально " + count + " записей");
        setCatalogUpdateStatus("Каталог проверен");
        return result;
    }

    public String getTechnicalCatalogStats() {
        refreshCatalogCounters();
        int filterCount = prefs.getInt(KEY_FILTER_CATALOG_COUNT, 0);
        int nsfwCount = prefs.getInt(KEY_NSFW_CATALOG_COUNT, 0);
        int total = filterCount + nsfwCount;
        int mode = getContentMode();
        int remaining = getRemainingForMode(mode, false);
        int unavailable = getTemporarilyUnavailableIdentities().size();
        String activeMode = mode == CONTENT_FILTER ? "Фильтр" : mode == CONTENT_ALL ? "Все" : "Обнажённая натура";
        String dynamic = new WikipediaNsfwCatalogUpdater(context).getStatus();
        return "Каталог: " + total
                + "\nФильтр: " + filterCount
                + "\nОбнажённая натура: " + nsfwCount
                + "\nЕщё не показано в режиме «" + activeMode + "»: " + remaining
                + "\nВременно недоступные изображения: " + unavailable
                + "\nАвтопоиск обнажённой натуры: " + dynamic;
    }

    public int getRemainingForMode(int mode, boolean rebuildIfEmpty) {
        try {
            JSONArray queue = new JSONArray(prefs.getString(queueKey(mode), "[]"));
            int index = Math.max(0, prefs.getInt(queueIndexKey(mode), 0));
            int remaining = Math.max(0, queue.length() - index);
            if (remaining == 0 && rebuildIfEmpty) {
                rebuildQueue(mode);
                queue = new JSONArray(prefs.getString(queueKey(mode), "[]"));
                index = Math.max(0, prefs.getInt(queueIndexKey(mode), 0));
                remaining = Math.max(0, queue.length() - index);
            }
            return remaining;
        } catch (Exception e) {
            return 0;
        }
    }

    public boolean canContinueCatalogUpdate(boolean adult) {
        return false;
    }

    public int getHistoryIndex() {
        return prefs.getInt(KEY_INDEX, -1);
    }

    public int getHistoryCount() {
        int value = prefs.getInt(KEY_HISTORY_COUNT, -1);
        if (value >= 0) return value;
        CatalogWorkScheduler.ensureInitialized(context);
        return 0;
    }

    public boolean canGoPrevious() {
        int index = getHistoryIndex();
        return index > 0 && getHistoryCount() > 0;
    }

    public boolean canGoForward() {
        int index = getHistoryIndex();
        int count = getHistoryCount();
        return index >= 0 && index < count - 1;
    }

    public int getContentMode() {
        int mode = prefs.getInt(KEY_CONTENT_MODE, CONTENT_FILTER);
        return mode < CONTENT_FILTER || mode > CONTENT_ADULT_ONLY ? CONTENT_FILTER : mode;
    }

    public void setContentMode(int mode) {
        if (mode < CONTENT_FILTER || mode > CONTENT_ADULT_ONLY) mode = CONTENT_FILTER;
        prefs.edit().putInt(KEY_CONTENT_MODE, mode).apply();
    }

    public void deleteLocalFile(String qid) {
        synchronized (DATA_LOCK) {
            try {
                ArtEntry target = findEntry(qid);
                String identity = target == null ? "" : target.canonicalKey();
                List<ArtEntry> history = readEntries(KEY_HISTORY);
                for (int i = 0; i < history.size(); i++) {
                    ArtEntry e = history.get(i);
                    if (e.qid.equals(qid) || (!identity.isEmpty() && identity.equals(e.canonicalKey()))) {
                        deleteFileQuietly(e.localPath);
                        history.set(i, e.withLocalPath(""));
                    }
                }
                writeEntries(KEY_HISTORY, history);
                List<ArtEntry> cacheIndex = readEntries(KEY_CACHE_INDEX);
                for (int i = 0; i < cacheIndex.size(); i++) {
                    ArtEntry entry = cacheIndex.get(i);
                    if (entry.qid.equals(qid) || (!identity.isEmpty() && identity.equals(entry.canonicalKey()))) {
                        cacheIndex.set(i, entry.withLocalPath(""));
                    }
                }
                writeEntries(KEY_CACHE_INDEX, cacheIndex);
                updateStatsLocked(history);
                refreshCurrentFromHistoryLocked(history);
            } catch (Exception ignored) { }
        }
    }

    public void clearOrdinaryCache() {
        synchronized (DATA_LOCK) {
            try {
                Set<String> protectedIds = identitySet(readEntries(KEY_FAVORITES));
                ArtEntry current = getCurrent();
                if (current != null) protectedIds.add(current.canonicalKey());

                List<ArtEntry> history = readEntries(KEY_HISTORY);
                for (int i = 0; i < history.size(); i++) {
                    ArtEntry entry = history.get(i);
                    if (!protectedIds.contains(entry.canonicalKey())) {
                        deleteFileQuietly(entry.localPath);
                        history.set(i, entry.withLocalPath(""));
                    }
                }
                writeEntries(KEY_HISTORY, history);

                List<ArtEntry> cacheIndex = readEntries(KEY_CACHE_INDEX);
                List<ArtEntry> kept = new ArrayList<>();
                for (ArtEntry entry : cacheIndex) {
                    if (protectedIds.contains(entry.canonicalKey()) && fileExists(entry.localPath)) {
                        kept.add(entry);
                    } else {
                        deleteFileQuietly(entry.localPath);
                    }
                }
                writeEntries(KEY_CACHE_INDEX, kept);
                updateStatsLocked(history);
                refreshCurrentFromHistoryLocked(history);
                prefs.edit().putLong(KEY_LAST_FETCH, 0L).apply();
                clearDirectory(new File(context.getCacheDir(), "art_temp"));
                clearDirectory(new File(context.getCacheDir(), "gallery_thumbs"));
                AppLogger.log(context, "clearCache", "ok", "current and favorites preserved");
            } catch (Exception e) {
                AppLogger.log(context, "clearCache", "error", e.getMessage());
            }
        }
    }

    public void clearHistory() {
        synchronized (DATA_LOCK) {
            prefs.edit().putString(KEY_HISTORY, "[]").putInt(KEY_INDEX, -1).remove(KEY_CURRENT)
                    .putInt(KEY_HISTORY_COUNT, 0)
                    .remove(KEY_QUEUE).putInt(KEY_QUEUE_INDEX, 0)
                    .remove(KEY_QUEUE_FILTER).remove(KEY_QUEUE_ALL).remove(KEY_QUEUE_ADULT)
                    .putInt(KEY_QUEUE_FILTER_INDEX, 0).putInt(KEY_QUEUE_ALL_INDEX, 0).putInt(KEY_QUEUE_ADULT_INDEX, 0)
                    .apply();
        }
    }

    public File downloadTemporaryThumbnail(ArtEntry entry) throws IOException {
        if (entry == null || entry.imageUrl.isEmpty()) throw new IOException(I18n.t(context, "Миниатюра недоступна", "Thumbnail unavailable"));
        if (!isDownloadNetworkAllowed()) {
            if (isWifiOnly() && hasNetwork()) throw new IOException(I18n.t(context, "Загрузка разрешена только по Wi-Fi", "Downloads are allowed over Wi-Fi only"));
            throw new IOException(I18n.t(context, "Нет подключения к интернету", "No internet connection"));
        }
        File dir = new File(context.getCacheDir(), "gallery_thumbs");
        if (!dir.exists() && !dir.mkdirs()) throw new IOException(I18n.t(context, "Не удалось создать временную папку", "Could not create a temporary folder"));
        File file = new File(dir, safeFileName(entry.qid) + ".img");
        if (file.exists() && file.length() > 0) return file;
        downloadFile(entry.imageUrl, file);
        return file;
    }

    public void clearTemporaryThumbnails() {
        clearDirectory(new File(context.getCacheDir(), "gallery_thumbs"));
    }

    private void maybeScheduleCatalogPrefetch(int mode) {
        if (getCachedCountFast() < MAX_CACHE_FILES) {
            CatalogWorkScheduler.schedulePrefetch(context);
        }
    }

    /** Загружает одну новую картину в кэш, не меняя текущий экран и историю. */
    public boolean prefetchOneArtwork() {
        if (!isDownloadNetworkAllowed() || getCachedEntries().size() >= MAX_CACHE_FILES) return false;

        synchronized (NETWORK_LOCK) {
            Exception lastError = null;
            int mode = getContentMode();
            List<ArtEntry> candidates;
            try {
                candidates = uncachedCandidatesForMode(mode);
                if (candidates.isEmpty() && mode == CONTENT_ADULT_ONLY) {
                    WikipediaNsfwCatalogUpdater.UpdateResult discovery =
                            new WikipediaNsfwCatalogUpdater(context).updateBatch(20, false);
                    onDynamicNsfwCatalogUpdated(discovery.added, discovery.status);
                    candidates = uncachedCandidatesForMode(mode);
                    if (discovery.moreRemaining) CatalogWorkScheduler.scheduleNsfwDiscoveryContinuation(context);
                }
            } catch (Exception e) {
                AppLogger.log(context, "cache-prefetch", "error", friendlyMessage(e));
                return false;
            }
            int maxAttempts = Math.min(mode == CONTENT_ADULT_ONLY ? 30 : 48, candidates.size());
            for (int attempt = 0; attempt < maxAttempts; attempt++) {
                ArtEntry candidate = candidates.get(attempt);
                try {
                    ArtEntry downloaded = downloadArtwork(candidate, mode == CONTENT_ADULT_ONLY);
                    if (!matchesContentMode(downloaded, mode) || isUnwanted(downloaded)) {
                        deleteFileQuietly(downloaded.localPath);
                        continue;
                    }
                    synchronized (DATA_LOCK) {
                        upsertCacheIndexLocked(downloaded);
                    }
                    AppLogger.log(context, "cache-prefetch", "ok", downloaded.qid);
                    return true;
                } catch (Exception e) {
                    lastError = e;
                    if (isImageUnavailableError(e)) {
                        markImageUnavailable(candidate);
                        continue;
                    }
                    if (isRateLimit(e) || isConnectionFailure(e)) break;
                }
            }
            if (lastError != null) {
                AppLogger.log(context, "cache-prefetch", "skip", friendlyMessage(lastError));
            } else if (candidates.isEmpty()) {
                AppLogger.log(context, "cache-prefetch", "complete",
                        "no uncached verified entries for mode=" + mode);
                if (mode == CONTENT_ADULT_ONLY) CatalogWorkScheduler.scheduleNsfwDiscovery(context, false);
            }
            return false;
        }
    }

    private List<ArtEntry> uncachedCandidatesForMode(int mode) throws IOException, JSONException {
        synchronized (DATA_LOCK) {
            Set<String> cached = new HashSet<>();
            for (ArtEntry entry : readEntries(KEY_CACHE_INDEX)) {
                if (fileExists(entry.localPath)) cached.add(entry.canonicalKey());
            }
            Set<String> disliked = blockingIdentitySet(readEntries(KEY_DISLIKES));
            Set<String> unavailable = getTemporarilyUnavailableIdentities();
            Set<String> unique = new HashSet<>();
            List<ArtEntry> priority = new ArrayList<>();
            List<ArtEntry> fallback = new ArrayList<>();
            for (ArtEntry entry : getBundledCatalogEntries()) {
                String identity = entry.canonicalKey();
                if (!unique.add(identity) || cached.contains(identity)
                        || isBlockedBy(disliked, entry) || unavailable.contains(identity)) continue;
                if (mode == CONTENT_ADULT_ONLY && !isVerifiedAdult(entry)) continue;
                if (!matchesContentMode(entry, mode) || isUnwanted(entry)) continue;
                if (hasDirectResolutionMetadata(entry)) priority.add(entry);
                else fallback.add(entry);
            }
            Collections.shuffle(priority, random);
            Collections.shuffle(fallback, random);
            priority.addAll(fallback);
            return priority;
        }
    }

    public int getEligibleCatalogCountForCurrentMode() {
        try {
            int mode = getContentMode();
            Set<String> unique = new HashSet<>();
            for (ArtEntry entry : getBundledCatalogEntries()) {
                String identity = entry.canonicalKey();
                if (!unique.add(identity)) continue;
                if (mode == CONTENT_ADULT_ONLY && !isVerifiedAdult(entry)) continue;
                if (!matchesContentMode(entry, mode) || isUnwanted(entry)) continue;
            }
            return unique.size();
        } catch (Exception e) {
            return 0;
        }
    }

    public int getUncachedCatalogCountForCurrentMode() {
        try {
            return uncachedCandidatesForMode(getContentMode()).size();
        } catch (Exception e) {
            return 0;
        }
    }

    private Set<String> shownIdentityKeys(List<ArtEntry> history, ArtEntry current, List<ArtEntry> cache) {
        Set<String> shown = identityKeys(current, false);
        for (ArtEntry entry : history) shown.addAll(identityKeys(entry, false));
        for (ArtEntry entry : cache) {
            if (entry.showCount > 0) shown.addAll(identityKeys(entry, false));
        }
        return shown;
    }

    private ArtEntry activateCachedArtwork(String reason, boolean requireUnseen) throws JSONException {
        synchronized (DATA_LOCK) {
            List<ArtEntry> cached = getCachedEntries();
            if (cached.isEmpty()) return null;
            List<ArtEntry> history = readEntries(KEY_HISTORY);
            ArtEntry current = readCurrentWithoutScheduling();
            boolean preferUnseen = requireUnseen || isOnlyNewMode();
            Set<String> shown = preferUnseen ? shownIdentityKeys(history, current, cached) : Collections.emptySet();
            Set<String> disliked = blockingIdentitySet(readEntries(KEY_DISLIKES));
            int mode = getContentMode();
            List<ArtEntry> eligible = new ArrayList<>();
            List<ArtEntry> unseen = new ArrayList<>();
            for (ArtEntry entry : cached) {
                if (!hasUsableLocalImage(entry) || isBlockedBy(disliked, entry)
                        || !matchesContentMode(entry, mode) || isUnwanted(entry)) continue;
                if (preferUnseen && entry.showCount == 0 && Collections.disjoint(shown, identityKeys(entry, false))) {
                    unseen.add(entry);
                }
                if (!requireUnseen) eligible.add(entry);
            }
            List<ArtEntry> choices = diverseCandidates(unseen.isEmpty() ? eligible : unseen, history, current);
            if (choices.isEmpty()) return null;
            ArtEntry selected = choices.get(0).markedShown();
            appendHistory(selected);
            AppLogger.log(context, unseen.isEmpty() ? "cache-fallback" : "only-new-cache", "ok", reason + " | " + selected.qid);
            return selected;
        }
    }

    private ArtEntry activateDownloadedArtwork(ArtEntry entry, boolean requireUnseen) throws JSONException {
        synchronized (DATA_LOCK) {
            ArtEntry current = readCurrentWithoutScheduling();
            if (sameSelectedArtwork(current, entry) || !matchesContentMode(entry, getContentMode())
                    || isBlockedBy(blockingIdentitySet(readEntries(KEY_DISLIKES)), entry)) return null;
            // Resolution can reveal an image or article shared with an already shown record.
            if (requireUnseen && !Collections.disjoint(identityKeys(entry, false),
                    shownIdentityKeys(readEntries(KEY_HISTORY), current, readEntries(KEY_CACHE_INDEX)))) return null;
            ArtEntry selected = entry.markedShown();
            appendHistory(selected);
            return selected;
        }
    }

    boolean sameSelectedArtwork(ArtEntry first, ArtEntry second) {
        return first != null && second != null && (first == second
                || !Collections.disjoint(identityKeys(first, false), identityKeys(second, false)));
    }

    List<ArtEntry> diverseCandidates(List<ArtEntry> pool, List<ArtEntry> history, ArtEntry current) {
        if (pool.isEmpty()) return Collections.emptyList();
        // History navigation updates a record in place. Keep the eight latest actual show times.
        List<ArtEntry> recent = new ArrayList<>(RECENT_TITLES + 1);
        for (int i = history.size() - 1; i >= 0; i--) {
            ArtEntry entry = history.get(i);
            int pos = 0;
            while (pos < recent.size() && recent.get(pos).lastShownAt >= entry.lastShownAt) pos++;
            if (pos < RECENT_TITLES) {
                recent.add(pos, entry);
                if (recent.size() > RECENT_TITLES) recent.remove(RECENT_TITLES);
            }
        }
        if (current != null && (recent.isEmpty() || !sameSelectedArtwork(current, recent.get(0)))) {
            recent.add(0, current);
        }
        Set<String> artists = current == null ? new HashSet<>() : diversityKeys(current, true);
        Set<String> titles = current == null ? new HashSet<>() : diversityKeys(current, false);
        for (int i = 0; i < Math.min(RECENT_TITLES, recent.size()); i++) {
            if (i < RECENT_ARTISTS) artists.addAll(diversityKeys(recent.get(i), true));
            titles.addAll(diversityKeys(recent.get(i), false));
        }

        Set<String> currentKeys = identityKeys(current, false);
        List<ArtEntry> preferred = new ArrayList<>();
        List<ArtEntry> recentTitle = new ArrayList<>();
        List<ArtEntry> recentArtist = new ArrayList<>();
        for (ArtEntry entry : pool) {
            if (entry == current || !Collections.disjoint(currentKeys, identityKeys(entry, false))) continue;
            if (!Collections.disjoint(artists, diversityKeys(entry, true))) recentArtist.add(entry);
            else if (!Collections.disjoint(titles, diversityKeys(entry, false))) recentTitle.add(entry);
            else preferred.add(entry);
        }
        Collections.shuffle(preferred, random);
        Collections.shuffle(recentTitle, random);
        Collections.shuffle(recentArtist, random);
        preferred.addAll(recentTitle);
        preferred.addAll(recentArtist);
        return preferred;
    }

    private Set<String> diversityKeys(ArtEntry entry, boolean artist) {
        String[] labels = artist ? new String[]{entry.artist, entry.artistRu, entry.artistEn}
                : new String[]{entry.title, entry.titleRu, entry.titleEn};
        Set<String> keys = new HashSet<>();
        for (String label : labels) {
            if (label.isEmpty() || (artist && ArtEntry.isUnknownArtist(label))) continue;
            if (!artist && (label.endsWith(")") || label.endsWith("）"))) label = ArtEntry.titleForWidget(label);
            String key = Normalizer.normalize(label.toLowerCase(Locale.ROOT).replace('ё', 'е'), Normalizer.Form.NFD);
            key = WORD_BREAKS.matcher(DIACRITICS.matcher(key).replaceAll("")).replaceAll(" ").trim();
            if (!artist) {
                if (key.startsWith("the ")) key = key.substring(4);
                key = JUDGEMENT.matcher(key).replaceAll("judgment");
            }
            if (!key.isEmpty() && (!artist || !ArtEntry.isUnknownArtist(key))) keys.add(key);
        }
        return keys;
    }

    private ArtEntry nextCatalogCandidate() throws IOException, JSONException {
        int mode = getContentMode();
        ArtEntry candidate = takeFromQueue(mode);
        if (candidate != null) return candidate;

        rebuildQueue(mode);
        candidate = takeFromQueue(mode);
        if (candidate != null) return candidate;

        if (mode == CONTENT_ADULT_ONLY && isDownloadNetworkAllowed()) {
            WikipediaNsfwCatalogUpdater.UpdateResult discovery =
                    new WikipediaNsfwCatalogUpdater(context).updateBatch(20, false);
            onDynamicNsfwCatalogUpdated(discovery.added, discovery.status);
            if (discovery.moreRemaining) CatalogWorkScheduler.scheduleNsfwDiscoveryContinuation(context);
            if (discovery.added > 0) {
                rebuildQueue(mode);
                candidate = takeFromQueue(mode);
                if (candidate != null) return candidate;
            }
        }

        throw new IOException(I18n.t(context, "Каталог повреждён или пуст", "The catalog is damaged or empty"));
    }

    private ArtEntry takeFromQueue(int mode) throws IOException, JSONException {
        synchronized (DATA_LOCK) {
            List<ArtEntry> catalog = getBundledCatalogEntries();
            Map<String, ArtEntry> byId = new HashMap<>();
            for (ArtEntry e : catalog) byId.put(e.qid, e);
            JSONArray queue = new JSONArray(prefs.getString(queueKey(mode), "[]"));
            int index = Math.max(0, prefs.getInt(queueIndexKey(mode), 0));
            Set<String> disliked = blockingIdentitySet(readEntries(KEY_DISLIKES));
            Set<String> unavailable = getTemporarilyUnavailableIdentities();
            Map<String, Integer> positions = new HashMap<>();
            List<ArtEntry> eligible = new ArrayList<>();
            for (int i = index; i < queue.length(); i++) {
                ArtEntry e = byId.get(queue.optString(i));
                if (e == null) continue;
                String identity = e.canonicalKey();
                if (positions.containsKey(identity) || isBlockedBy(disliked, e) || unavailable.contains(identity)) continue;
                if (!matchesContentMode(e, mode) || isUnwanted(e)) continue;
                positions.put(identity, i);
                eligible.add(e);
            }
            List<ArtEntry> choices = diverseCandidates(eligible, readEntries(KEY_HISTORY), readCurrentWithoutScheduling());
            if (choices.isEmpty()) {
                prefs.edit().putInt(queueIndexKey(mode), queue.length()).apply();
                return null;
            }
            ArtEntry selected = choices.get(0);
            // Consume the selected slot without discarding unselected candidates.
            int selectedIndex = positions.get(selected.canonicalKey());
            queue.put(selectedIndex, queue.optString(index));
            queue.put(index, selected.qid);
            prefs.edit().putString(queueKey(mode), queue.toString()).putInt(queueIndexKey(mode), index + 1).apply();
            return selected;
        }
    }

    private void rebuildQueue(int mode) throws IOException, JSONException {
        synchronized (DATA_LOCK) {
            List<ArtEntry> catalog = getBundledCatalogEntries();
            Set<String> shown = isOnlyNewMode() ? identitySet(readEntries(KEY_HISTORY)) : new HashSet<>();
            shown.addAll(identitySet(readEntries(KEY_CACHE_INDEX)));
            Set<String> disliked = blockingIdentitySet(readEntries(KEY_DISLIKES));
            Set<String> unavailable = getTemporarilyUnavailableIdentities();
            Set<String> queued = new HashSet<>();
            List<String> priorityIds = new ArrayList<>();
            List<String> searchIds = new ArrayList<>();
            for (ArtEntry e : catalog) {
                String identity = e.canonicalKey();
                if (isBlockedBy(disliked, e) || shown.contains(identity) || unavailable.contains(identity) || !queued.add(identity)) continue;
                if (mode == CONTENT_ADULT_ONLY && !isVerifiedAdult(e)) continue;
                if (isUnwanted(e) || !matchesContentMode(e, mode)) continue;
                if (hasDirectResolutionMetadata(e)) priorityIds.add(e.qid);
                else searchIds.add(e.qid);
            }
            Collections.shuffle(priorityIds, random);
            Collections.shuffle(searchIds, random);
            priorityIds.addAll(searchIds);
            JSONArray queue = new JSONArray();
            for (String id : priorityIds) queue.put(id);
            prefs.edit().putString(queueKey(mode), queue.toString()).putInt(queueIndexKey(mode), 0).apply();
        }
    }

    private boolean hasDirectResolutionMetadata(ArtEntry entry) {
        if (entry == null) return false;
        String source = safe(entry.sourceUrl).toLowerCase(Locale.ROOT);
        return isCuratedAdultId(entry.qid)
                || isRealQid(entry.qid)
                || !safe(entry.imageUrl).isEmpty()
                || source.contains("ru.wikipedia.org/wiki/")
                || source.contains("en.wikipedia.org/wiki/");
    }

    private String queueKey(int mode) {
        if (mode == CONTENT_ADULT_ONLY) return KEY_QUEUE_ADULT;
        if (mode == CONTENT_ALL) return KEY_QUEUE_ALL;
        return KEY_QUEUE_FILTER;
    }

    private String queueIndexKey(int mode) {
        if (mode == CONTENT_ADULT_ONLY) return KEY_QUEUE_ADULT_INDEX;
        if (mode == CONTENT_ALL) return KEY_QUEUE_ALL_INDEX;
        return KEY_QUEUE_FILTER_INDEX;
    }

    private void clearModeQueuesLocked() {
        prefs.edit()
                .remove(KEY_QUEUE_FILTER).remove(KEY_QUEUE_ALL).remove(KEY_QUEUE_ADULT)
                .putInt(KEY_QUEUE_FILTER_INDEX, 0)
                .putInt(KEY_QUEUE_ALL_INDEX, 0)
                .putInt(KEY_QUEUE_ADULT_INDEX, 0)
                .apply();
    }

    // Поиск кандидатов выполняется только по встроенным метаданным.
    // Сеть используется отдельно для загрузки изображения и статьи Wikipedia.org.

    private ArtEntry findReusableLocalEntry(ArtEntry candidate) {
        synchronized (DATA_LOCK) {
            try {
                Set<String> candidateKeys = identityKeys(candidate, false);
                for (String key : new String[]{KEY_CACHE_INDEX, KEY_HISTORY, KEY_FAVORITES}) {
                    List<ArtEntry> entries = readEntries(key);
                    for (int i = entries.size() - 1; i >= 0; i--) {
                        ArtEntry existing = entries.get(i);
                        if (!hasUsableLocalImage(existing) || Collections.disjoint(candidateKeys, identityKeys(existing, false))) continue;
                        return new ArtEntry(
                                isRealQid(existing.qid) ? existing.qid : candidate.qid,
                                richer(candidate.title, existing.title),
                                ArtEntry.isUnknownArtist(candidate.artist) ? existing.artist : candidate.artist,
                                richer(existing.description, candidate.description),
                                richer(existing.titleRu, candidate.titleRu),
                                richer(existing.titleEn, candidate.titleEn),
                                richer(existing.artistRu, candidate.artistRu),
                                richer(existing.artistEn, candidate.artistEn),
                                richer(existing.descriptionRu, candidate.descriptionRu),
                                richer(existing.descriptionEn, candidate.descriptionEn),
                                joinAliasText(existing.searchAliases, candidate.searchAliases),
                                richer(existing.sourceLanguage, candidate.sourceLanguage),
                                richer(existing.imageUrl, candidate.imageUrl),
                                richer(existing.originalImageUrl, candidate.originalImageUrl),
                                existing.localPath,
                                richer(existing.sourceUrl, candidate.sourceUrl),
                                richer(existing.instanceLabel, candidate.instanceLabel),
                                richer(existing.materialLabel, candidate.materialLabel),
                                richer(existing.genreLabel, candidate.genreLabel),
                                existing.addedAt,
                                existing.lastShownAt,
                                existing.showCount,
                                existing.explicitContent || candidate.explicitContent);
                    }
                }
            } catch (Exception ignored) { }
        }
        return null;
    }

    private ArtEntry downloadArtwork(ArtEntry candidate) throws IOException, JSONException {
        return downloadArtwork(candidate, false);
    }

    private ArtEntry downloadArtwork(ArtEntry candidate, boolean quickNetwork) throws IOException, JSONException {
        ArtEntry resolved = hasBundledWikipediaPayload(candidate)
                ? candidate
                : resolveWikipediaMetadata(candidate, quickNetwork);
        String standardUrl = resolved.imageUrl;
        String originalUrl = resolved.originalImageUrl;

        if (originalUrl == null || originalUrl.isEmpty()) originalUrl = standardUrl;
        if (standardUrl == null || standardUrl.isEmpty()) {
            throw new IOException(I18n.t(context, "Изображение произведения не найдено", "Artwork image not found"));
        }
        if (standardUrl.toLowerCase(Locale.ROOT).matches(".*\\.svg(?:\\?.*)?$")) {
            throw new IOException(I18n.t(context, "Векторный файл пропущен", "Vector file skipped"));
        }

        File dir = new File(context.getFilesDir(), "art_cache");
        if (!dir.exists() && !dir.mkdirs()) throw new IOException(I18n.t(context, "Не удалось создать папку кэша", "Could not create the cache folder"));
        String cacheBase = "art_" + Integer.toHexString(candidate.canonicalKey().hashCode());
        File tmp = new File(dir, cacheBase + "_" + System.currentTimeMillis() + ".tmp");
        downloadFile(standardUrl, tmp, quickNetwork);
        File stem = new File(dir, cacheBase);
        deleteFileQuietly(stem.getAbsolutePath() + ".jpg");
        deleteFileQuietly(stem.getAbsolutePath() + ".png");
        File processed;
        try {
            processed = ImageProcessor.processToStandard(tmp, stem);
        } finally {
            deleteFileQuietly(tmp.getAbsolutePath());
        }
        return resolved.withDownloadedData(resolved.description, standardUrl, originalUrl,
                processed.getAbsolutePath());
    }

    private boolean hasBundledWikipediaPayload(ArtEntry entry) {
        if (entry == null) return false;
        String source = safe(entry.sourceUrl).toLowerCase(Locale.ROOT);
        String image = safe(entry.imageUrl).toLowerCase(Locale.ROOT);
        String genre = safe(entry.genreLabel).toLowerCase(Locale.ROOT);
        boolean exactArticle = source.startsWith("https://ru.wikipedia.org/wiki/")
                || source.startsWith("https://en.wikipedia.org/wiki/");
        boolean raster = !image.isEmpty() && !image.matches(".*\\.(svg|tif|tiff|pdf|djvu)(?:\\?.*)?$");
        boolean marker = genre.contains("bundled-filter") || genre.contains("bundled-nsfw") || genre.contains("dynamic-nsfw");
        return marker && exactArticle && raster && !safe(entry.description).trim().isEmpty();
    }

    private ArtEntry resolveWikipediaMetadata(ArtEntry candidate, boolean quickNetwork)
            throws IOException, JSONException {
        // Единственная цепочка разрешения: точная статья в русской Википедии,
        // затем точная статья в английской Википедии. Описание всегда берётся
        // из вступления найденной статьи, а не составляется из тегов каталога.
        WikipediaInfo wikipedia = resolveWikipediaInfo(candidate, quickNetwork);
        if (wikipedia == null || wikipedia.sourceUrl.isEmpty()) {
            throw new IOException(I18n.t(context, "Статья произведения не найдена", "Artwork article not found"));
        }
        if (wikipedia.description.trim().isEmpty()) {
            throw new IOException(I18n.t(context, "Описание произведения не найдено", "Artwork description not found"));
        }

        String title = wikipedia.pageTitle.isEmpty() ? candidate.title : wikipedia.pageTitle;
        String standard = wikipedia.standardUrl.isEmpty() ? candidate.imageUrl : wikipedia.standardUrl;
        String original = wikipedia.originalUrl.isEmpty() ? candidate.originalImageUrl : wikipedia.originalUrl;
        if (original == null || original.isEmpty()) original = standard;

        ArtEntry resolved = candidate.withResolvedWikipedia(title, wikipedia.description,
                wikipedia.language, standard, original, wikipedia.sourceUrl);
        if (isRealQid(wikipedia.qid) && !wikipedia.qid.equalsIgnoreCase(resolved.qid)) {
            resolved = new ArtEntry(wikipedia.qid, resolved.title, resolved.artist, resolved.description,
                    resolved.titleRu, resolved.titleEn, resolved.artistRu, resolved.artistEn,
                    resolved.descriptionRu, resolved.descriptionEn, resolved.searchAliases,
                    resolved.sourceLanguage, resolved.imageUrl, resolved.originalImageUrl,
                    resolved.localPath, resolved.sourceUrl, resolved.instanceLabel,
                    resolved.materialLabel, resolved.genreLabel, resolved.addedAt,
                    resolved.lastShownAt, resolved.showCount, resolved.explicitContent);
        }
        String inferredArtist = extractArtistFromDescription(wikipedia.description);
        if (ArtEntry.isUnknownArtist(resolved.artist) && !ArtEntry.isUnknownArtist(inferredArtist)) {
            resolved = withResolvedArtist(resolved, inferredArtist, wikipedia.language);
        }
        return resolved;
    }


    private ArtEntry withResolvedArtist(ArtEntry entry, String artist, String language) {
        String value = safe(artist).trim();
        if (ArtEntry.isUnknownArtist(value)) return entry;
        String ru = entry.artistRu;
        String en = entry.artistEn;
        if (LanguageManager.RU.equals(language)) ru = value;
        else if (LanguageManager.EN.equals(language)) en = value;
        return new ArtEntry(entry.qid, entry.title, value, entry.description,
                entry.titleRu, entry.titleEn, ru, en,
                entry.descriptionRu, entry.descriptionEn, entry.searchAliases, entry.sourceLanguage,
                entry.imageUrl, entry.originalImageUrl, entry.localPath, entry.sourceUrl,
                entry.instanceLabel, entry.materialLabel, entry.genreLabel,
                entry.addedAt, entry.lastShownAt, entry.showCount, entry.explicitContent);
    }

    private String extractArtistFromDescription(String description) {
        String text = safe(description).replaceAll("\\s+", " ").trim();
        if (text.isEmpty()) return "";
        String[] patterns = new String[]{
                "(?i) by the [^.,;]{0,80}? artist ([A-Z][\\p{L} .’'\\-]{2,80})",
                "(?i) by ([A-Z][\\p{L} .’'\\-]{2,80})",
                "(?i) executed in \\d{3,4} by the [^.,;]{0,80}? artist ([A-Z][\\p{L} .’'\\-]{2,80})",
                "(?i) painted by ([A-Z][\\p{L} .’'\\-]{2,80})",
                "(?i) created by ([A-Z][\\p{L} .’'\\-]{2,80})"
        };
        for (String pattern : patterns) {
            java.util.regex.Matcher m = java.util.regex.Pattern.compile(pattern).matcher(text);
            if (!m.find()) continue;
            String value = m.group(1).trim();
            value = value.replaceAll("\\s*\\([^)]*\\)", "").replaceAll("\\s+", " ").trim();
            value = value.replaceAll("(?i)\\s+(in|on|between|from|for|with)$", "").trim();
            if (!ArtEntry.isUnknownArtist(value) && value.length() <= 80) return value;
        }
        return "";
    }

    private WikipediaInfo resolveWikipediaInfo(ArtEntry candidate, boolean quickNetwork)
            throws IOException, JSONException {
        WikipediaInfo russian = null;
        WikipediaInfo english = null;

        boolean curatedExact = safe(candidate.genreLabel).toLowerCase(Locale.ROOT).contains("bundled-filter")
                || safe(candidate.genreLabel).toLowerCase(Locale.ROOT).contains("bundled-nsfw")
                || safe(candidate.genreLabel).toLowerCase(Locale.ROOT).contains("dynamic-nsfw")
                || safe(candidate.genreLabel).toLowerCase(Locale.ROOT).contains("verified-wikipedia");
        if (candidate.sourceUrl.contains("ru.wikipedia.org/wiki/")) {
            String title = pageTitleFromArticle(candidate.sourceUrl, candidate.title);
            russian = fetchWikipediaInfo("ru", title, quickNetwork);
            if (!curatedExact && !isWikipediaMatch(candidate, russian)) russian = null;
        } else if (candidate.sourceUrl.contains("en.wikipedia.org/wiki/")) {
            String title = pageTitleFromArticle(candidate.sourceUrl, candidate.title);
            english = fetchWikipediaInfo("en", title, quickNetwork);
            if (!curatedExact && !isWikipediaMatch(candidate, english)) english = null;
        }

        if (russian == null) {
            String ruTitle = searchWikipediaTitle(candidate, "ru", quickNetwork);
            if (!ruTitle.isEmpty()) {
                WikipediaInfo value = fetchWikipediaInfo("ru", ruTitle, quickNetwork);
                if (isWikipediaMatch(candidate, value)) russian = value;
            }
        }

        // Русская статья имеет приоритет. Если статья найдена, но у неё нет
        // изображения, английская статья используется только как источник
        // изображения, а ссылка и описание остаются русскими.
        if (russian != null && russian.hasRasterImage() && !russian.description.isEmpty()) return russian;

        if (english == null) {
            String enTitle = searchWikipediaTitle(candidate, "en", quickNetwork);
            if (!enTitle.isEmpty()) {
                WikipediaInfo value = fetchWikipediaInfo("en", enTitle, quickNetwork);
                if (isWikipediaMatch(candidate, value)) english = value;
            }
        }

        if (russian != null && !russian.description.isEmpty()
                && english != null && english.hasRasterImage()) {
            return new WikipediaInfo("ru", russian.pageTitle, russian.description,
                    english.standardUrl, english.originalUrl, russian.sourceUrl,
                    russian.qid.isEmpty() ? english.qid : russian.qid,
                    russian.categories + " " + english.categories);
        }
        if (english != null && english.hasRasterImage() && !english.description.isEmpty()) return english;
        return russian != null && !russian.description.isEmpty() ? russian : english;
    }

    private String searchWikipediaTitle(ArtEntry candidate, String language, boolean quickNetwork)
            throws IOException, JSONException {
        String title = ArtEntry.titleForWidget(candidate.title).trim();
        String artist = candidate.artist.trim();
        String queryText = "\"" + title + "\" " + artist;
        String url = "https://" + language + ".wikipedia.org/w/api.php?action=query"
                + "&format=json&formatversion=2&list=search&srlimit=8&srnamespace=0"
                + "&srprop=snippet&srsearch=" + urlEncode(queryText);
        JSONObject root = readJson(url, quickNetwork);
        JSONObject query = root.optJSONObject("query");
        JSONArray results = query == null ? null : query.optJSONArray("search");
        if (results == null || results.length() == 0) {
            queryText = (title + " " + artist).trim();
            url = "https://" + language + ".wikipedia.org/w/api.php?action=query"
                    + "&format=json&formatversion=2&list=search&srlimit=8&srnamespace=0"
                    + "&srprop=snippet&srsearch=" + urlEncode(queryText);
            root = readJson(url, quickNetwork);
            query = root.optJSONObject("query");
            results = query == null ? null : query.optJSONArray("search");
        }
        if (results == null) return "";
        String bestTitle = "";
        int bestScore = Integer.MIN_VALUE;
        for (int i = 0; i < results.length(); i++) {
            JSONObject row = results.optJSONObject(i);
            if (row == null) continue;
            String resultTitle = row.optString("title", "");
            String snippet = row.optString("snippet", "").replaceAll("<[^>]+>", " ");
            int score = wikipediaSearchScore(candidate, resultTitle, snippet);
            if (score > bestScore) {
                bestScore = score;
                bestTitle = resultTitle;
            }
        }
        return bestScore >= 12 ? bestTitle : "";
    }

    private int wikipediaSearchScore(ArtEntry candidate, String resultTitle, String snippet) {
        String expected = normalizeForMatch(ArtEntry.titleForWidget(candidate.title));
        String found = normalizeForMatch(resultTitle);
        String contextText = normalizeForMatch(resultTitle + " " + snippet);
        int score = 0;
        if (!expected.isEmpty() && expected.equals(found)) score += 14;
        else if (!expected.isEmpty() && (found.contains(expected) || expected.contains(found))) score += 8;

        int matchedTitleTokens = 0;
        int meaningfulTitleTokens = 0;
        for (String token : expected.split(" ")) {
            if (token.length() < 4) continue;
            meaningfulTitleTokens++;
            if (contextText.contains(token)) {
                score += 2;
                matchedTitleTokens++;
            }
        }
        String artist = normalizeForMatch(candidate.artist);
        boolean artistMatched = false;
        for (String token : artist.split(" ")) {
            if (token.length() >= 4 && contextText.contains(token)) {
                score += 6;
                artistMatched = true;
                break;
            }
        }
        if (meaningfulTitleTokens > 0 && matchedTitleTokens == 0) score -= 12;
        if (meaningfulTitleTokens <= 1 && !artistMatched) score -= 12;
        return score;
    }

    private WikipediaInfo fetchWikipediaInfo(String language, String pageTitle, boolean quickNetwork)
            throws IOException, JSONException {
        String apiUrl = "https://" + language + ".wikipedia.org/w/api.php?action=query"
                + "&format=json&formatversion=2&redirects=1"
                + "&prop=extracts%7Cpageimages%7Cpageprops%7Ccategories"
                + "&exintro=1&explaintext=1&cllimit=max&clshow=!hidden"
                + "&piprop=thumbnail%7Coriginal%7Cname"
                + "&pithumbsize=1600"
                + "&titles=" + urlEncode(pageTitle);
        JSONObject json = readJson(apiUrl, quickNetwork);
        JSONObject query = json.optJSONObject("query");
        JSONArray pages = query == null ? null : query.optJSONArray("pages");
        JSONObject page = pages == null || pages.length() == 0 ? null : pages.optJSONObject(0);
        if (page == null || page.optBoolean("missing", false)) return null;
        String extract = page.optString("extract", "").trim();
        JSONObject thumb = page.optJSONObject("thumbnail");
        JSONObject original = page.optJSONObject("original");
        String standard = thumb == null ? "" : thumb.optString("source", "");
        String originalUrl = original == null ? "" : original.optString("source", "");
        if (standard.isEmpty()) standard = originalUrl;
        if (originalUrl.isEmpty()) originalUrl = standard;
        String finalTitle = page.optString("title", pageTitle);
        String source = "https://" + language + ".wikipedia.org/wiki/"
                + encodePath(finalTitle.replace(' ', '_'));
        JSONObject props = page.optJSONObject("pageprops");
        String qid = props == null ? "" : props.optString("wikibase_item", "");
        if (standard.isEmpty() && qid.matches("Q\\d+")) {
            String[] p18 = resolveExactP18(qid, quickNetwork);
            standard = p18[0];
            originalUrl = p18[1];
        }
        JSONArray categoriesArray = page.optJSONArray("categories");
        StringBuilder categories = new StringBuilder();
        if (categoriesArray != null) {
            for (int i = 0; i < categoriesArray.length(); i++) {
                JSONObject category = categoriesArray.optJSONObject(i);
                if (category == null) continue;
                if (categories.length() > 0) categories.append(' ');
                categories.append(category.optString("title", ""));
            }
        }
        return new WikipediaInfo(language, finalTitle,
                extract.isEmpty() ? "" : shortDescription(extract),
                standard, originalUrl, source, qid, categories.toString());
    }

    private String[] resolveExactP18(String qid, boolean quickNetwork)
            throws IOException, JSONException {
        String url = "https://www.wikidata.org/w/api.php?action=wbgetentities"
                + "&format=json&ids=" + urlEncode(qid) + "&props=claims";
        JSONObject root = readJson(url, quickNetwork);
        JSONObject entities = root.optJSONObject("entities");
        JSONObject entity = entities == null ? null : entities.optJSONObject(qid);
        JSONObject claims = entity == null ? null : entity.optJSONObject("claims");
        JSONArray images = claims == null ? null : claims.optJSONArray("P18");
        JSONObject claim = images == null || images.length() == 0 ? null : images.optJSONObject(0);
        JSONObject mainsnak = claim == null ? null : claim.optJSONObject("mainsnak");
        JSONObject datavalue = mainsnak == null ? null : mainsnak.optJSONObject("datavalue");
        String filename = datavalue == null ? "" : datavalue.optString("value", "").trim();
        if (filename.isEmpty()) return new String[]{"", ""};
        String encoded = encodePath(filename.replace(' ', '_'));
        String original = "https://commons.wikimedia.org/wiki/Special:Redirect/file/" + encoded;
        String standard = original + "?width=1600";
        return new String[]{standard, original};
    }

    private boolean isWikipediaMatch(ArtEntry candidate, WikipediaInfo info) {
        if (info == null) return false;
        String expectedTitle = normalizeForMatch(ArtEntry.titleForWidget(candidate.title));
        String pageTitle = normalizeForMatch(info.pageTitle);
        String rawContext = info.pageTitle + " " + info.description + " " + info.categories;
        if (isNonPaintingPage(rawContext)) return false;
        String haystack = normalizeForMatch(rawContext);

        int titleMatches = 0;
        int titleTokens = 0;
        for (String token : expectedTitle.split(" ")) {
            if (token.length() < 4) continue;
            titleTokens++;
            if (haystack.contains(token)) titleMatches++;
        }
        boolean titleExact = !expectedTitle.isEmpty()
                && (expectedTitle.equals(pageTitle) || pageTitle.contains(expectedTitle) || expectedTitle.contains(pageTitle));

        boolean artistMatched = ArtEntry.isUnknownArtist(candidate.artist);
        for (String token : normalizeForMatch(candidate.artist).split(" ")) {
            if (token.length() >= 4 && haystack.contains(token)) {
                artistMatched = true;
                break;
            }
        }
        boolean painting = containsPaintingMarker(haystack);
        boolean titleStrong = titleExact || (titleTokens >= 2 && titleMatches >= Math.min(2, titleTokens));
        if (!painting || !titleStrong || !artistMatched) return false;

        boolean explicitMarker = containsExplicitArtMarker(haystack);
        if (candidate.explicitContent && !explicitMarker) return false;
        if (!candidate.explicitContent && explicitMarker) return false;
        return true;
    }

    private boolean containsPaintingMarker(String text) {
        return text.contains(" картина") || text.contains(" картины")
                || text.contains(" живопис") || text.contains(" полотно")
                || text.contains(" painting") || text.contains(" paintings")
                || text.contains(" painted") || text.contains(" oil on canvas")
                || text.contains(" oil on panel") || text.contains(" fresco")
                || text.contains(" mural") || text.contains(" tempera")
                || text.contains(" watercolor") || text.contains(" watercolour")
                || text.contains(" panel painting");
    }

    private boolean containsExplicitArtMarker(String text) {
        String[] markers = new String[]{
                "обнаж", "эрот", "ню ", "купаль", "одалиск", "венер", "дана",
                "леда", "сусанна", "вирсав", "андромед", "адам и ева", "нимф",
                " nude", "nudity", "erotic", "bather", "bathing", "odalisque",
                "venus", "danae", "leda", "susanna", "bathsheba", "andromeda",
                "adam and eve", "nymph"
        };
        for (String marker : markers) if (text.contains(marker)) return true;
        return false;
    }

    private String normalizeForMatch(String value) {
        return (value == null ? "" : value.toLowerCase(Locale.ROOT))
                .replace('ё', 'е')
                .replaceAll("[^\\p{L}\\p{N}]+", " ")
                .trim();
    }

    private static final class WikipediaInfo {
        final String language;
        final String pageTitle;
        final String description;
        final String standardUrl;
        final String originalUrl;
        final String sourceUrl;
        final String qid;
        final String categories;

        WikipediaInfo(String language, String pageTitle, String description,
                      String standardUrl, String originalUrl, String sourceUrl,
                      String qid, String categories) {
            this.language = language == null ? "" : language;
            this.pageTitle = pageTitle == null ? "" : pageTitle;
            this.description = description == null ? "" : description;
            this.standardUrl = standardUrl == null ? "" : standardUrl;
            this.originalUrl = originalUrl == null ? this.standardUrl : originalUrl;
            this.sourceUrl = sourceUrl == null ? "" : sourceUrl;
            this.qid = qid == null ? "" : qid;
            this.categories = categories == null ? "" : categories;
        }

        boolean hasRasterImage() {
            String lower = standardUrl.toLowerCase(Locale.ROOT);
            return !standardUrl.isEmpty() && !lower.matches(".*\\.svg(?:\\?.*)?$");
        }
    }

    public boolean needsWikipediaDescription(ArtEntry entry) {
        if (entry == null) return false;
        String source = safe(entry.sourceUrl).toLowerCase(Locale.ROOT);
        if (!source.contains("wikipedia.org/wiki/")) return false;
        return safe(entry.description).isEmpty() || isPreparedCatalogDescription(entry.description);
    }

    public ArtEntry refreshCurrentWikipediaDescription() throws IOException, JSONException {
        try { initializeStorageInBackground(); }
        catch (JSONException | IOException e) { throw e; }
        catch (Exception e) { throw new IOException(I18n.t(context, "Не удалось подготовить локальный каталог", "Could not prepare the local catalog"), e); }

        synchronized (NETWORK_LOCK) {
            ArtEntry current = getCurrent();
            if (current == null || !needsWikipediaDescription(current)) return current;
            ArtEntry refreshed = resolveWikipediaMetadata(current, false);
            synchronized (DATA_LOCK) {
                List<ArtEntry> history = readEntries(KEY_HISTORY);
                int index = prefs.getInt(KEY_INDEX, -1);
                if (index >= 0 && index < history.size()) {
                    ArtEntry old = history.get(index);
                    refreshed = copyWikipediaMetadata(refreshed, old.localPath,
                            old.addedAt, old.lastShownAt, old.showCount);
                    history.set(index, refreshed);
                    writeEntries(KEY_HISTORY, history);
                    updateStatsLocked(history);
                }
                refreshFavoriteMetadataLocked(current, refreshed);
                prefs.edit().putString(KEY_CURRENT, refreshed.toJson().toString()).apply();
            }
            return refreshed;
        }
    }

    private ArtEntry copyWikipediaMetadata(ArtEntry source, String localPath,
                                           long addedAt, long lastShownAt, int showCount) {
        return new ArtEntry(source.qid, source.title, source.artist, source.description,
                source.titleRu, source.titleEn, source.artistRu, source.artistEn,
                source.descriptionRu, source.descriptionEn, source.sourceLanguage,
                source.imageUrl, source.originalImageUrl, localPath, source.sourceUrl,
                source.instanceLabel, source.materialLabel, source.genreLabel,
                addedAt, lastShownAt, showCount, source.explicitContent);
    }

    private void refreshFavoriteMetadataLocked(ArtEntry oldEntry, ArtEntry refreshed) throws JSONException {
        List<ArtEntry> favorites = readEntries(KEY_FAVORITES);
        boolean changed = false;
        String oldKey = oldEntry.canonicalKey();
        for (int i = 0; i < favorites.size(); i++) {
            ArtEntry favorite = favorites.get(i);
            if (!favorite.qid.equals(oldEntry.qid) && !favorite.canonicalKey().equals(oldKey)) continue;
            favorites.set(i, copyWikipediaMetadata(refreshed, favorite.localPath,
                    favorite.addedAt, favorite.lastShownAt, favorite.showCount));
            changed = true;
        }
        if (changed) writeEntries(KEY_FAVORITES, favorites);
    }

    private boolean isPreparedCatalogDescription(String description) {
        String text = safe(description).toLowerCase(Locale.ROOT);
        return (text.startsWith("«") && text.contains("» — произведение художника "))
                || text.contains("в произведении присутствует изображение обнажённого тела")
                || text.contains("основные темы:")
                || text.contains("произведение относят к")
                || text.contains("темы и стиль:");
    }

    private void clearPreparedDescriptionsLocked(String key) throws JSONException {
        List<ArtEntry> entries = readEntries(key);
        boolean changed = false;
        for (int i = 0; i < entries.size(); i++) {
            ArtEntry entry = entries.get(i);
            if (!isPreparedCatalogDescription(entry.description)) continue;
            entries.set(i, new ArtEntry(entry.qid, entry.title, entry.artist, "",
                    entry.imageUrl, entry.originalImageUrl, entry.localPath, entry.sourceUrl,
                    entry.instanceLabel, entry.materialLabel, entry.genreLabel,
                    entry.addedAt, entry.lastShownAt, entry.showCount, entry.explicitContent));
            changed = true;
        }
        if (changed) writeEntries(key, entries);
    }

    private void clearPreparedCurrentDescriptionLocked() {
        try {
            String raw = prefs.getString(KEY_CURRENT, "");
            if (raw == null || raw.trim().isEmpty()) return;
            ArtEntry entry = ArtEntry.fromJson(new JSONObject(raw));
            if (!isPreparedCatalogDescription(entry.description)) return;
            ArtEntry cleaned = new ArtEntry(entry.qid, entry.title, entry.artist, "",
                    entry.imageUrl, entry.originalImageUrl, entry.localPath, entry.sourceUrl,
                    entry.instanceLabel, entry.materialLabel, entry.genreLabel,
                    entry.addedAt, entry.lastShownAt, entry.showCount, entry.explicitContent);
            prefs.edit().putString(KEY_CURRENT, cleaned.toJson().toString()).apply();
        } catch (Exception e) {
            AppLogger.log(context, "description-migration", "skip", friendlyMessage(e));
        }
    }

    private ArtEntry ensureLocalImage(ArtEntry entry) throws IOException, JSONException {
        if (entry == null) return null;
        // Installing or navigating to an already cached artwork must remain an
        // entirely local operation. Description refresh is handled separately.
        if (fileExists(entry.localPath)) return entry;
        return downloadArtwork(entry);
    }

    private void upsertCacheIndexLocked(ArtEntry entry) throws JSONException {
        if (entry == null || !fileExists(entry.localPath) || isLegacyStarterEntry(entry)) return;
        List<ArtEntry> index = readEntries(KEY_CACHE_INDEX);
        String identity = cacheIdentityKey(entry);
        int existingPosition = -1;
        ArtEntry existing = null;
        List<ArtEntry> cleaned = new ArrayList<>(index.size() + 1);
        for (ArtEntry old : index) {
            if (!fileExists(old.localPath) || isLegacyStarterEntry(old)) continue;
            if (identity.equals(cacheIdentityKey(old))) {
                if (existingPosition < 0) {
                    existingPosition = cleaned.size();
                    existing = old;
                    cleaned.add(old);
                }
                continue;
            }
            cleaned.add(old);
        }

        ArtEntry stable = existing == null ? entry : copyWithAddedAt(entry, existing.addedAt);
        if (existingPosition >= 0) cleaned.set(existingPosition, stable);
        else cleaned.add(stable);
        writeEntries(KEY_CACHE_INDEX, cleaned);
        prefs.edit().putInt(KEY_CACHE_COUNT, cleaned.size()).apply();
    }

    private ArtEntry copyWithAddedAt(ArtEntry entry, long addedAt) {
        return new ArtEntry(entry.qid, entry.title, entry.artist, entry.description,
                entry.titleRu, entry.titleEn, entry.artistRu, entry.artistEn,
                entry.descriptionRu, entry.descriptionEn, entry.sourceLanguage,
                entry.imageUrl, entry.originalImageUrl, entry.localPath, entry.sourceUrl,
                entry.instanceLabel, entry.materialLabel, entry.genreLabel,
                addedAt,
                entry.lastShownAt, entry.showCount, entry.explicitContent);
    }

    private void appendHistory(ArtEntry entry) throws JSONException {
        synchronized (DATA_LOCK) {
            List<ArtEntry> history = readEntries(KEY_HISTORY);
            history.add(entry);
            while (history.size() > MAX_HISTORY_RECORDS) history.remove(0);
            writeEntries(KEY_HISTORY, history);
            upsertCacheIndexLocked(entry);
            updateStatsLocked(history);
            prefs.edit().putInt(KEY_INDEX, history.size() - 1)
                    .putString(KEY_CURRENT, entry.toJson().toString()).apply();
        }
    }

    private void replaceHistoryEntry(ArtEntry entry) throws JSONException {
        synchronized (DATA_LOCK) {
            List<ArtEntry> history = readEntries(KEY_HISTORY);
            int index = prefs.getInt(KEY_INDEX, -1);
            if (index >= 0 && index < history.size()) {
                history.set(index, entry);
                writeEntries(KEY_HISTORY, history);
                upsertCacheIndexLocked(entry);
                updateStatsLocked(history);
                prefs.edit().putString(KEY_CURRENT, entry.toJson().toString()).apply();
            }
        }
    }

    private void enforceCacheLimit() throws JSONException {
        synchronized (DATA_LOCK) {
            List<ArtEntry> history = readEntries(KEY_HISTORY);
            List<ArtEntry> cache = readEntries(KEY_CACHE_INDEX);
            Set<String> protectedIds = identitySet(readEntries(KEY_FAVORITES));
            ArtEntry current = readCurrentWithoutScheduling();
            if (current != null) protectedIds.add(current.canonicalKey());

            LinkedHashMap<String, ArtEntry> unique = new LinkedHashMap<>();
            long total = 0L;
            for (ArtEntry entry : cache) {
                if (!fileExists(entry.localPath)) continue;
                String identity = entry.canonicalKey();
                if (unique.containsKey(identity)) continue;
                unique.put(identity, entry);
                total += new File(entry.localPath).length();
            }
            for (ArtEntry entry : history) {
                if (!fileExists(entry.localPath)) continue;
                String identity = entry.canonicalKey();
                if (unique.containsKey(identity)) continue;
                unique.put(identity, entry);
                total += new File(entry.localPath).length();
            }

            long configured = getGalleryCacheLimitBytes();
            long target = configured < 0L ? Long.MAX_VALUE : configured;
            File filesDir = context.getFilesDir();
            long usable = filesDir == null ? Long.MAX_VALUE : filesDir.getUsableSpace();
            if (usable < STORAGE_RESERVE_BYTES) {
                long needToFree = STORAGE_RESERVE_BYTES - usable;
                target = Math.min(target, Math.max(0L, total - needToFree));
            }
            if (total <= target) {
                updateStatsLocked(history);
                return;
            }

            List<ArtEntry> victims = new ArrayList<>();
            for (ArtEntry entry : unique.values()) {
                if (!protectedIds.contains(entry.canonicalKey())) victims.add(entry);
            }
            Collections.sort(victims, Comparator.comparingLong(e ->
                    e.lastShownAt > 0L ? e.lastShownAt : e.addedAt));

            Set<String> removed = new HashSet<>();
            for (ArtEntry victim : victims) {
                if (total <= target) break;
                File file = new File(victim.localPath);
                long bytes = file.exists() ? file.length() : 0L;
                deleteFileQuietly(victim.localPath);
                total = Math.max(0L, total - bytes);
                removed.add(victim.canonicalKey());
            }
            if (!removed.isEmpty()) {
                for (int i = 0; i < history.size(); i++) {
                    ArtEntry entry = history.get(i);
                    if (removed.contains(entry.canonicalKey())) history.set(i, entry.withLocalPath(""));
                }
                List<ArtEntry> cleaned = new ArrayList<>();
                for (ArtEntry entry : cache) {
                    if (removed.contains(entry.canonicalKey())) continue;
                    if (fileExists(entry.localPath)) cleaned.add(entry);
                }
                writeEntries(KEY_HISTORY, history);
                writeEntries(KEY_CACHE_INDEX, cleaned);
                refreshCurrentFromHistoryLocked(history);
            }
            updateStatsLocked(history);
        }
    }

    private int findVictim(List<ArtEntry> history, Set<String> dislikes, Set<String> favorites,
                           int currentIndex, boolean dislikedOnly) {
        int victim = -1;
        long oldest = Long.MAX_VALUE;
        for (int i = 0; i < history.size(); i++) {
            ArtEntry e = history.get(i);
            String identity = e.canonicalKey();
            if (!fileExists(e.localPath) || i == currentIndex || favorites.contains(identity)) continue;
            if (dislikedOnly && !dislikes.contains(identity)) continue;
            if (!dislikedOnly && dislikes.contains(identity)) continue;
            if (e.lastShownAt < oldest) {
                oldest = e.lastShownAt;
                victim = i;
            }
        }
        return victim;
    }

    private void clearLocalPathInHistory(String qid) throws JSONException {
        ArtEntry target = findEntry(qid);
        String identity = target == null ? "" : target.canonicalKey();
        List<ArtEntry> history = readEntries(KEY_HISTORY);
        for (int i = 0; i < history.size(); i++) {
            ArtEntry e = history.get(i);
            if (e.qid.equals(qid) || (!identity.isEmpty() && identity.equals(e.canonicalKey()))) {
                history.set(i, e.withLocalPath(""));
            }
        }
        writeEntries(KEY_HISTORY, history);
        updateStatsLocked(history);
        refreshCurrentFromHistoryLocked(history);
    }

    private void removeFromQueue(String qid) {
        synchronized (DATA_LOCK) {
            ArtEntry target = findEntry(qid);
            String identity = target == null ? "" : target.canonicalKey();
            Map<String, String> identitiesById = new HashMap<>();
            try {
                for (ArtEntry e : getBundledCatalogEntries()) identitiesById.put(e.qid, e.canonicalKey());
            } catch (Exception ignored) { }
            for (int mode : new int[]{CONTENT_FILTER, CONTENT_ALL, CONTENT_ADULT_ONLY}) {
                try {
                    String key = queueKey(mode);
                    JSONArray queue = new JSONArray(prefs.getString(key, "[]"));
                    JSONArray out = new JSONArray();
                    for (int i = 0; i < queue.length(); i++) {
                        String id = queue.optString(i, "");
                        String queuedIdentity = identitiesById.get(id);
                        if (qid.equals(id)) continue;
                        if (!identity.isEmpty() && identity.equals(queuedIdentity)) continue;
                        out.put(id);
                    }
                    prefs.edit().putString(key, out.toString()).putInt(queueIndexKey(mode), 0).apply();
                } catch (Exception ignored) { }
            }
        }
    }

    private void migrateIfNeeded() {
        if (prefs.getBoolean(KEY_MIGRATED, false)) return;
        synchronized (DATA_LOCK) {
            if (prefs.getBoolean(KEY_MIGRATED, false)) return;
            try {
                List<ArtEntry> history = readEntries(KEY_HISTORY);
                writeEntries(KEY_HISTORY, history);
                updateStatsLocked(history);
                refreshCurrentFromHistoryLocked(history);
                List<ArtEntry> catalog = readEntries(KEY_CATALOG);
                if (catalog.isEmpty()) addFallbackCatalogLocked();
                else {
                    List<ArtEntry> unique = uniqueById(catalog);
                    writeEntries(KEY_CATALOG, unique);
                    prefs.edit().putInt(KEY_CATALOG_COUNT, unique.size()).apply();
                }
                if (!prefs.contains(KEY_CATALOG_OFFSET)) {
                    int oldCount = catalog.size();
                    prefs.edit().putInt(KEY_CATALOG_OFFSET, oldCount >= 800 ? 1000 : 0).apply();
                }
                prefs.edit().putBoolean(KEY_MIGRATED, true).remove(KEY_QUEUE).putInt(KEY_QUEUE_INDEX, 0).apply();
            } catch (Exception e) {
                AppLogger.log(context, "migration", "error", e.getMessage());
                prefs.edit().putBoolean(KEY_MIGRATED, true).apply();
            }
        }
    }

    private void ensureV10Ready() {
        if (prefs.getBoolean(KEY_V10_READY, false)) return;
        synchronized (DATA_LOCK) {
            if (prefs.getBoolean(KEY_V10_READY, false)) return;
            try {
                List<ArtEntry> catalog = readEntries(KEY_CATALOG);
                List<ArtEntry> cleaned = new ArrayList<>();
                for (ArtEntry e : catalog) {
                    boolean adult = isCuratedAdultId(e.qid) || classifyExplicit(e.title, e.description, e.genreLabel);
                    cleaned.add(new ArtEntry(e.qid, e.title, e.artist, e.description, e.imageUrl,
                            e.originalImageUrl, e.localPath, e.sourceUrl, e.instanceLabel,
                            e.materialLabel, e.genreLabel, e.addedAt, e.lastShownAt, e.showCount, adult));
                }
                Set<String> ids = idSet(cleaned);
                for (ArtEntry e : curatedAdultCatalog()) {
                    if (ids.add(e.qid)) cleaned.add(e);
                }
                cleaned = uniqueById(cleaned);
                writeEntries(KEY_CATALOG, cleaned);
                clearModeQueuesLocked();
                prefs.edit().putInt(KEY_CATALOG_COUNT, cleaned.size())
                        .putBoolean(KEY_V10_READY, true)
                        .remove(KEY_QUEUE).putInt(KEY_QUEUE_INDEX, 0)
                        .apply();
                AppLogger.log(context, "migration", "v10", "catalog=" + cleaned.size());
            } catch (Exception e) {
                AppLogger.log(context, "migration", "v10 error", e.getMessage());
                prefs.edit().putBoolean(KEY_V10_READY, true).apply();
            }
        }
    }

    private void ensureV11_2Ready() {
        if (prefs.getBoolean(KEY_V11_2_READY, false)) return;
        synchronized (DATA_LOCK) {
            if (prefs.getBoolean(KEY_V11_2_READY, false)) return;
            try {
                ArtEntry current = getCurrent();
                String currentIdentity = current == null ? "" : current.canonicalKey();

                List<ArtEntry> catalog = mergeEquivalentEntries(readEntries(KEY_CATALOG), false);
                List<ArtEntry> favorites = mergeEquivalentEntries(readEntries(KEY_FAVORITES), false);
                List<ArtEntry> dislikes = mergeEquivalentEntries(readEntries(KEY_DISLIKES), true);
                List<ArtEntry> history = mergeEquivalentEntries(readEntries(KEY_HISTORY), false);

                writeEntries(KEY_CATALOG, catalog);
                writeEntries(KEY_FAVORITES, favorites);
                writeEntries(KEY_DISLIKES, dislikes);
                writeEntries(KEY_HISTORY, history);

                int newIndex = history.isEmpty() ? -1 : history.size() - 1;
                if (!currentIdentity.isEmpty()) {
                    for (int i = 0; i < history.size(); i++) {
                        if (currentIdentity.equals(history.get(i).canonicalKey())) newIndex = i;
                    }
                }
                SharedPreferences.Editor editor = prefs.edit()
                        .putInt(KEY_INDEX, newIndex)
                        .putInt(KEY_CATALOG_COUNT, catalog.size())
                        .putBoolean(KEY_V11_2_READY, true);
                if (newIndex >= 0) editor.putString(KEY_CURRENT, history.get(newIndex).toJson().toString());
                else editor.remove(KEY_CURRENT);
                editor.apply();

                clearModeQueuesLocked();
                updateStatsLocked(history);
                deleteOrphanCacheFiles(history, favorites);
                AppLogger.log(context, "migration", "v11.2", "history=" + history.size() + ", catalog=" + catalog.size());
            } catch (Exception e) {
                AppLogger.log(context, "migration", "v11.2 error", e.getMessage());
                // Не отмечаем миграцию завершённой: при следующем запуске
                // приложение повторит безопасную очистку дублей.
            }
        }
    }

    private void ensureV11_3Ready() {
        if (prefs.getBoolean(KEY_V11_3_READY, false)) return;
        synchronized (DATA_LOCK) {
            if (prefs.getBoolean(KEY_V11_3_READY, false)) return;
            try {
                ensureCuratedAdultCatalogLocked();

                // Сбрасываем старую очередь 18+, которая могла содержать
                // ложноположительные и уже просмотренные записи из v11.2.
                prefs.edit()
                        .remove(KEY_QUEUE_ADULT)
                        .putInt(KEY_QUEUE_ADULT_INDEX, 0)
                        .putBoolean(KEY_V11_3_READY, true)
                        .apply();

                AppLogger.log(context, "migration", "v11.3", "adult queue reset");
            } catch (Exception e) {
                AppLogger.log(context, "migration", "v11.3 error", e.getMessage());
                // Не отмечаем миграцию завершённой, чтобы повторить её безопасно.
            }
        }
    }

    private void ensureV11_4Ready() {
        if (prefs.getBoolean(KEY_V11_4_READY, false)) return;
        synchronized (DATA_LOCK) {
            if (prefs.getBoolean(KEY_V11_4_READY, false)) return;
            try {
                prefs.edit()
                        .remove(KEY_QUEUE_ADULT)
                        .putInt(KEY_QUEUE_ADULT_INDEX, 0)
                        .putInt(KEY_ADULT_CATALOG_OFFSET, 0)
                        .putBoolean(KEY_ADULT_CATALOG_END, false)
                        .putBoolean(KEY_V11_4_READY, true)
                        .apply();
                AppLogger.log(context, "migration", "v11.4", "adult pagination enabled");
            } catch (Exception e) {
                AppLogger.log(context, "migration", "v11.4 error", e.getMessage());
            }
        }
    }

    /** Объединяет одинаковые произведения по статье/метаданным, а не только по QID. */
    private List<ArtEntry> mergeEquivalentEntries(List<ArtEntry> source, boolean stripLocalPath) {
        Map<String, ArtEntry> merged = new java.util.LinkedHashMap<>();
        for (ArtEntry entry : source) {
            ArtEntry value = stripLocalPath ? entry.withLocalPath("") : entry;
            String key = value.canonicalKey();
            ArtEntry old = merged.get(key);
            if (old == null) merged.put(key, value);
            else merged.put(key, mergeEquivalent(old, value, stripLocalPath));
        }
        return new ArrayList<>(merged.values());
    }

    private ArtEntry mergeEquivalent(ArtEntry a, ArtEntry b, boolean stripLocalPath) {
        ArtEntry preferred = preferEntry(a, b);
        ArtEntry other = preferred == a ? b : a;
        String qid = isRealQid(a.qid) ? a.qid : (isRealQid(b.qid) ? b.qid : preferred.qid);
        String path = stripLocalPath ? "" : (fileExists(preferred.localPath) ? preferred.localPath : other.localPath);
        if (!stripLocalPath && fileExists(a.localPath) && fileExists(b.localPath)
                && !a.localPath.equals(b.localPath)) {
            String keep = path;
            String remove = keep.equals(a.localPath) ? b.localPath : a.localPath;
            deleteFileQuietly(remove);
        }
        return new ArtEntry(qid,
                richer(preferred.title, other.title),
                ArtEntry.isUnknownArtist(preferred.artist) ? other.artist : preferred.artist,
                richer(preferred.description, other.description),
                richer(preferred.titleRu, other.titleRu),
                richer(preferred.titleEn, other.titleEn),
                richer(preferred.artistRu, other.artistRu),
                richer(preferred.artistEn, other.artistEn),
                richer(preferred.descriptionRu, other.descriptionRu),
                richer(preferred.descriptionEn, other.descriptionEn),
                joinAliasText(preferred.searchAliases, other.searchAliases),
                richer(preferred.sourceLanguage, other.sourceLanguage),
                richer(preferred.imageUrl, other.imageUrl),
                richer(preferred.originalImageUrl, other.originalImageUrl),
                path,
                richer(preferred.sourceUrl, other.sourceUrl),
                richer(preferred.instanceLabel, other.instanceLabel),
                richer(preferred.materialLabel, other.materialLabel),
                richer(preferred.genreLabel, other.genreLabel),
                Math.min(a.addedAt, b.addedAt),
                Math.max(a.lastShownAt, b.lastShownAt),
                Math.max(a.showCount, b.showCount),
                a.explicitContent || b.explicitContent);
    }

    private ArtEntry preferEntry(ArtEntry a, ArtEntry b) {
        if (fileExists(a.localPath) != fileExists(b.localPath)) return fileExists(a.localPath) ? a : b;
        if (isRealQid(a.qid) != isRealQid(b.qid)) return isRealQid(a.qid) ? a : b;
        return a.lastShownAt >= b.lastShownAt ? a : b;
    }

    private boolean isRealQid(String value) {
        return value != null && value.matches("(?i)Q\\d+");
    }

    private String richer(String first, String second) {
        String a = safe(first);
        String b = safe(second);
        if (a.isEmpty()) return b;
        if (b.isEmpty()) return a;
        return a.length() >= b.length() ? a : b;
    }

    private void deleteOrphanCacheFiles(List<ArtEntry> history, List<ArtEntry> favorites) {
        Set<String> keep = new HashSet<>();
        for (ArtEntry e : history) if (fileExists(e.localPath)) keep.add(new File(e.localPath).getAbsolutePath());
        for (ArtEntry e : favorites) if (fileExists(e.localPath)) keep.add(new File(e.localPath).getAbsolutePath());
        try {
            for (ArtEntry e : readEntries(KEY_CACHE_INDEX)) {
                if (fileExists(e.localPath)) keep.add(new File(e.localPath).getAbsolutePath());
            }
        } catch (Exception ignored) { }
        File dir = new File(context.getFilesDir(), "art_cache");
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File file : files) {
            if (file.isFile() && !keep.contains(file.getAbsolutePath())) file.delete();
        }
    }

    private void ensureCuratedAdultCatalogLocked() throws JSONException {
        List<ArtEntry> catalog = readEntries(KEY_CATALOG);
        Set<String> identities = identitySet(catalog);
        boolean changed = false;
        for (ArtEntry e : curatedAdultCatalog()) {
            if (identities.add(e.canonicalKey())) {
                catalog.add(e);
                changed = true;
            }
        }
        if (changed) {
            catalog = mergeEquivalentEntries(catalog, false);
            writeEntries(KEY_CATALOG, catalog);
            prefs.edit().putInt(KEY_CATALOG_COUNT, catalog.size()).apply();
            clearModeQueuesLocked();
        }
    }

    private List<ArtEntry> curatedAdultCatalog() {
        List<ArtEntry> out = new ArrayList<>();
        out.add(adultFallback("adult:origin-world", "Происхождение мира", "Гюстав Курбе", "Происхождение мира (картина)"));
        out.add(adultFallback("adult:nude-maja", "Обнажённая маха", "Франсиско Гойя", "Обнажённая маха"));
        out.add(adultFallback("adult:olympia", "Олимпия", "Эдуард Мане", "Олимпия (картина)"));
        out.add(adultFallback("adult:grande-odalisque", "Большая одалиска", "Жан Огюст Доминик Энгр", "Большая одалиска"));
        out.add(adultFallback("adult:venus-urbino", "Венера Урбинская", "Тициан", "Венера Урбинская"));
        out.add(adultFallback("adult:birth-venus", "Рождение Венеры", "Сандро Боттичелли", "Рождение Венеры"));
        out.add(adultFallback("adult:sleeping-venus", "Спящая Венера", "Джорджоне", "Спящая Венера"));
        out.add(adultFallback("adult:rokeby-venus", "Венера перед зеркалом", "Диего Веласкес", "Венера перед зеркалом"));
        out.add(adultFallback("adult:three-graces", "Три грации", "Питер Пауль Рубенс", "Три грации (картина Рубенса)"));
        out.add(adultFallback("adult:turkish-bath", "Турецкая баня", "Жан Огюст Доминик Энгр", "Турецкая баня (картина)"));
        out.add(adultFallback("adult:danae-rembrandt", "Даная", "Рембрандт", "Даная (картина Рембрандта)"));
        out.add(adultFallback("adult:danae-titian", "Даная", "Тициан", "Даная (картина Тициана)"));
        out.add(adultFallback("adult:luncheon-grass", "Завтрак на траве", "Эдуард Мане", "Завтрак на траве (картина Мане)"));
        out.add(adultFallback("adult:bathers-renoir", "Большие купальщицы", "Пьер Огюст Ренуар", "Большие купальщицы (картина Ренуара)"));
        out.add(adultFallback("adult:nana-manet", "Нана", "Эдуард Мане", "Нана (картина)"));
        return out;
    }

    private ArtEntry adultFallback(String qid, String title, String artist, String pageTitle) {
        String source = "https://ru.wikipedia.org/wiki/" + pageTitle.replace(' ', '_');
        return ArtEntry.catalog(qid, title, artist, "", "", source, "картина", "", "ню", true);
    }

    private boolean isCuratedAdultId(String qid) {
        return qid != null && qid.startsWith("adult:");
    }

    private void addFallbackCatalogLocked() throws JSONException {
        List<ArtEntry> catalog = readEntries(KEY_CATALOG);
        Set<String> ids = identitySet(catalog);
        for (ArtEntry e : fallbackCatalog()) if (ids.add(e.canonicalKey())) catalog.add(e);
        writeEntries(KEY_CATALOG, catalog);
        prefs.edit().putInt(KEY_CATALOG_COUNT, catalog.size()).apply();
    }

    private List<ArtEntry> fallbackCatalog() {
        List<ArtEntry> out = new ArrayList<>();
        out.add(fallback("Q12418", "Мона Лиза", "Леонардо да Винчи", "Мона Лиза"));
        out.add(fallback("Q151047", "Сотворение Адама", "Микеланджело", "Сотворение Адама"));
        out.add(fallback("Q185372", "Рождение Венеры", "Сандро Боттичелли", "Рождение Венеры"));
        out.add(fallback("Q166713", "Девушка с жемчужной серёжкой", "Ян Вермеер", "Девушка с жемчужной серёжкой"));
        out.add(fallback("Q219831", "Ночной дозор", "Рембрандт", "Ночной дозор"));
        out.add(fallback("Q160112", "Менины", "Диего Веласкес", "Менины"));
        out.add(fallback("Q178426", "Плот „Медузы“", "Теодор Жерико", "Плот «Медузы»"));
        out.add(fallback("Q219344", "Свобода, ведущая народ", "Эжен Делакруа", "Свобода, ведущая народ"));
        out.add(fallback("Q188855", "Звёздная ночь", "Винсент ван Гог", "Звёздная ночь"));
        out.add(fallback("Q130994", "Крик", "Эдвард Мунк", "Крик (картина)"));
        out.add(fallback("Q45585", "Девятый вал", "Иван Айвазовский", "Девятый вал"));
        out.add(fallback("Q394558", "Бурлаки на Волге", "Илья Репин", "Бурлаки на Волге"));
        out.add(fallback("Q321303", "Чёрный квадрат", "Казимир Малевич", "Чёрный квадрат"));
        return out;
    }

    private ArtEntry fallback(String qid, String title, String artist, String pageTitle) {
        String source = "https://ru.wikipedia.org/wiki/" + pageTitle.replace(' ', '_');
        return ArtEntry.catalog(qid, title, artist, "", "", source, "картина", "", "", false);
    }

    private boolean isUnwanted(ArtEntry e) {
        if (e == null) return true;
        String text = (e.title + " " + e.description + " " + e.sourceUrl + " "
                + e.instanceLabel + " " + e.materialLabel + " " + e.genreLabel).toLowerCase(Locale.ROOT);
        if (isFamousMonumental(e)) return false;
        if (isKnownBadEntry(e, text)) return true;
        if (isNonPaintingPage(text)) return true;
        String[] always = new String[]{
                "алтар", "altarpiece", "retable", "ретабло", "церковный интерьер", "church interior",
                "архитектурный фрагмент", "architectural fragment", "museum interior", "экспозици",
                "предмет прикладного", "decorative object", "археологический объект",
                "sculpture", "statue", "installation", "public art", "monument", "museum exhibit"
        };
        for (String s : always) if (text.contains(s)) return true;
        String[] conditional = new String[]{
                "икон", "icon", "фреск", "fresco", "mural", "настенная роспись", "wall painting",
                "мозаик", "mosaic", "триптих", "triptych", "полиптих", "polyptych",
                "декоративная панель", "археологический фрагмент"
        };
        for (String s : conditional) {
            if (text.contains(s) && ArtEntry.isUnknownArtist(e.artist)) return true;
            if ((text.contains("икон") || text.contains("altarpiece") || text.contains("алтар")) && text.contains(s)) return true;
        }
        return false;
    }

    private boolean isKnownBadEntry(ArtEntry e, String text) {
        String q = safe(e.qid).toUpperCase(Locale.ROOT);
        String source = safe(e.sourceUrl).toLowerCase(Locale.ROOT);
        if (q.equals("Q7743269") || source.contains("the_jim_morrison_triptych")
                || text.contains("breitenbach_triptych")) return true;
        if (q.equals("Q98457249") || source.contains("wandering_rocks")
                || text.contains("wandering rocks")) return true;
        if (source.contains("hieronymus_bosch") || normalizeForMatch(e.title).equals("hieronymus bosch")) return true;
        if (source.contains("national_gallery_of_ireland") || normalizeForMatch(e.title).equals("national gallery of ireland")) return true;
        String normalizedTitle = normalizeForMatch(e.title);
        if (source.endsWith("/canvas") || source.contains("/canvas?") || normalizedTitle.equals("canvas")) return true;
        return false;
    }

    private boolean isNonPaintingPage(String text) {
        String normalized = normalizeForMatch(text);
        String[] biography = new String[]{
                "born", "died", "biography", "known for", "was a dutch painter", "was a painter",
                "художник родился", "родился", "умер", "биография"
        };
        for (String marker : biography) {
            if (normalized.contains(normalizeForMatch(marker)) && !containsPaintingMarker(text)) return true;
        }
        boolean hasPaintingMarker = containsPaintingMarker(text);
        String[] institutionStrong = new String[]{
                "is an art museum", "is a museum", "art museum in", "museum in",
                "national gallery of", "established in", "founded in", "director", "website",
                "key holdings", "художественный музей", "основан", "директор"
        };
        for (String marker : institutionStrong) {
            if (normalized.contains(normalizeForMatch(marker))) return true;
        }
        String[] institutionWeak = new String[]{
                "museum", "gallery", "collection", "institution", "organization",
                "музей", "галерея", "коллекция", "учреждение", "организация"
        };
        for (String marker : institutionWeak) {
            if (normalized.contains(normalizeForMatch(marker)) && !hasPaintingMarker) return true;
        }
        String[] nonPainting = new String[]{
                "sculpture", "statue", "installation", "public art", "monument", "steel sculpture",
                "скульптура", "статуя", "инсталляция", "памятник"
        };
        for (String marker : nonPainting) if (normalized.contains(normalizeForMatch(marker))) return true;
        String[] materialsAndTechniques = new String[]{
                "canvas fabric", "canvas is", "is an extremely durable", "painting support",
                "art material", "painting material", "painting technique", "medium", "stretcher",
                "gesso", "acrylic paint", "oil paint", "watercolor technique", "painting surface",
                "холст ткань", "материал", "техника живописи", "грунт", "подрамник"
        };
        for (String marker : materialsAndTechniques) if (normalized.contains(normalizeForMatch(marker))) return true;
        return false;
    }

    private boolean isFamousMonumental(ArtEntry e) {
        String t = e.title.toLowerCase(Locale.ROOT);
        return t.contains("сотворение адама") || t.contains("тайная вечеря")
                || t.contains("страшный суд") || t.contains("афинская школа");
    }

    private boolean hasUsableLocalImage(ArtEntry entry) {
        if (entry == null || entry.localPath.isEmpty()) return false;
        File image = new File(entry.localPath);
        return image.isFile() && image.length() > 0;
    }

    private boolean isImageUnavailableError(Exception e) {
        String message = e == null || e.getMessage() == null ? "" : e.getMessage().toLowerCase(Locale.ROOT);
        return message.contains("не найдено подходящее изображение")
                || message.contains("статья произведения не найдена")
                || message.contains("описание произведения не найдено")
                || message.contains("изображение произведения не найдено")
                || message.contains("изображение или статья не найдены")
                || message.contains("у страницы нет подходящего изображения")
                || message.contains("у страницы нет изображения")
                || message.contains("векторный файл пропущен")
                || message.contains("no suitable image")
                || message.contains("artwork article not found")
                || message.contains("artwork description not found")
                || message.contains("artwork image not found")
                || message.contains("image or article not found")
                || message.contains("page has no image")
                || message.contains("vector file skipped");
    }

    private boolean isAdultQueueExhaustedError(Exception e) {
        String message = e == null || e.getMessage() == null ? "" : e.getMessage().toLowerCase(Locale.ROOT);
        return message.contains("подходящие произведения nsfw временно не найдены")
                || message.contains("обнажённая натура")
                || message.contains("nude art catalog");
    }

    private void markImageUnavailable(ArtEntry entry) {
        if (entry == null) return;
        synchronized (DATA_LOCK) {
            String identity = entry.canonicalKey();
            if (identity.isEmpty()) return;
            try {
                JSONObject map = new JSONObject(prefs.getString(KEY_UNAVAILABLE_UNTIL, "{}"));
                map.put(identity, System.currentTimeMillis() + TEMP_UNAVAILABLE_MS);
                prefs.edit().putString(KEY_UNAVAILABLE_UNTIL, map.toString()).apply();
                AppLogger.log(context, "image", "temporarily-unavailable", entry.qid + " | " + identity);
            } catch (Exception e) {
                AppLogger.log(context, "image", "temporary-mark-error", friendlyMessage(e));
            }
        }
    }

    private boolean isConnectionFailure(Exception e) {
        if (!(e instanceof IOException)) return false;
        IOException io = (IOException) e;
        if (isTransientNetwork(io)) return true;
        String message = io.getMessage() == null ? "" : io.getMessage().toLowerCase(Locale.ROOT);
        return message.contains("нет подключения")
                || message.contains("dns временно недоступен")
                || message.contains("сервер не ответил вовремя")
                || message.contains("no internet connection")
                || message.contains("dns is temporarily unavailable")
                || message.contains("server did not respond in time");
    }

    private boolean matchesContentMode(ArtEntry e, int mode) {
        if (mode == CONTENT_ALL) return true;
        if (mode == CONTENT_ADULT_ONLY) return isVerifiedAdult(e);
        return !e.explicitContent;
    }

    /**
     * Строгая проверка для режима 18+.
     * В очередь попадают только произведения из проверенной подборки
     * либо реальные Wikidata-записи, совпадающие с ней по каноническому ключу.
     * Простого keyword-флага explicitContent недостаточно: он давал ложные
     * срабатывания и долгий перебор неподходящих записей.
     */
    private boolean isVerifiedAdult(ArtEntry entry) {
        if (entry == null) return false;
        if (hasDisallowedChildSubjectForAdult(entry)) return false;
        if (isCuratedAdultId(entry.qid)) return true;
        String genre = safe(entry.genreLabel).toLowerCase(Locale.ROOT);
        if (entry.explicitContent && (genre.contains("preloaded-nsfw")
                || genre.contains("bundled-nsfw") || genre.contains("dynamic-nsfw")
                || genre.contains("starter-nsfw"))) return true;
        String key = entry.canonicalKey();
        for (ArtEntry curated : curatedAdultCatalog()) {
            if (key.equals(curated.canonicalKey())) return true;
        }
        synchronized (DATA_LOCK) {
            return readStringArraySet(KEY_ADULT_CONFIRMED).contains(key);
        }
    }

    private boolean hasDisallowedChildSubjectForAdult(ArtEntry entry) {
        String text = (safe(entry.title) + " " + safe(entry.titleRu) + " " + safe(entry.titleEn)
                + " " + safe(entry.description) + " " + safe(entry.descriptionRu)
                + " " + safe(entry.descriptionEn) + " " + safe(entry.genreLabel))
                .toLowerCase(Locale.ROOT).replace('ё', 'е');
        if (text.trim().isEmpty()) return false;

        boolean cupid = containsAny(text, new String[]{
                "cupid", "amor", "putti", "putto", "cherub", "амур", "купидон", "путти"
        });
        boolean adultNude = containsAny(text, new String[]{
                "venus", "aphrodite", "венера", "афродита", "danae", "danaë", "даная",
                "leda", "леда", "susanna", "сусанна", "bathsheba", "вирсавия",
                "odalisque", "одалиска", "reclining nude", "female nude", "male nude",
                "nude woman", "nude man", "обнаженная женщина", "обнажённая женщина",
                "обнаженный мужчина", "обнажённый мужчина", "eve", "adam", "ева", "адам"
        });
        boolean religiousChild = containsAny(text, new String[]{
                "madonna and child", "virgin and child", "holy family", "infant jesus",
                "baby jesus", "child jesus", "christ child", "мадонна с младенцем",
                "богоматерь с младенцем", "дева с младенцем", "святое семейство", "младенец иисус"
        });
        if (cupid && adultNude && !religiousChild) return false;
        return religiousChild || containsAny(text, new String[]{
                "nude child", "nude children", "naked child", "naked children",
                " child", "children", "infant", " baby", " boy", " girl",
                "youth", "adolescent", "minor", "обнаженный ребенок", "обнажённый ребёнок",
                "обнаженные дети", "обнажённые дети", "ребенок", "ребёнок", "дети",
                "младенец", "младенцем", "мальчик", "девочка", "юноша", "отрок",
                "подросток", "несовершеннолет"
        });
    }

    private boolean containsAny(String text, String[] needles) {
        if (text == null || needles == null) return false;
        for (String needle : needles) {
            if (needle != null && !needle.isEmpty() && text.contains(needle)) return true;
        }
        return false;
    }

    private boolean classifyExplicit(String title, String description, String genre) {
        String t = safe(title).toLowerCase(Locale.ROOT);
        String g = safe(genre).toLowerCase(Locale.ROOT);
        String d = safe(description).toLowerCase(Locale.ROOT);

        String[] knownTitles = new String[]{
                "происхождение мира", "l'origine du monde", "обнажённая маха", "обнаженная маха",
                "большая одалиска", "турецкая баня", "венера урбинская", "спящая венера",
                "венера перед зеркалом", "олимпия"
        };
        for (String value : knownTitles) if (t.contains(value)) return true;

        String[] strongTitleOrGenre = new String[]{
                "эротичес", "erotic", "pornograph", "порнограф", "обнажённая натура",
                "обнаженная натура", "nude painting", "nude art", "ню", "одалиск"
        };
        for (String value : strongTitleOrGenre) {
            if (t.contains(value) || g.contains(value)) return true;
        }

        String[] explicitDescription = new String[]{
                "генитал", "половой акт", "sexual intercourse", "vulva", "vagina", "penis",
                "masturbat", "эротическая сцена", "эротическая картина"
        };
        for (String value : explicitDescription) if (d.contains(value)) return true;

        return false;
    }

    private String shortDescription(String extract) {
        String text = safe(extract).replaceAll("\\s+", " ").trim();
        if (text.isEmpty()) return "Краткое описание отсутствует";
        String[] sentences = text.split("(?<=[.!?])\\s+");
        StringBuilder sb = new StringBuilder();
        for (String sentence : sentences) {
            String s = sentence.trim();
            if (s.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(s);
            if (sb.length() >= 420 || countSentenceEnds(sb.toString()) >= 5) break;
        }
        String result = sb.length() == 0 ? text : sb.toString();
        if (result.length() > 760) result = result.substring(0, 760).trim() + "…";
        return result;
    }

    private int countSentenceEnds(String s) {
        int count = 0;
        for (int i = 0; i < s.length(); i++) if (s.charAt(i) == '.' || s.charAt(i) == '!' || s.charAt(i) == '?') count++;
        return count;
    }

    private List<ArtEntry> readEntries(String key) throws JSONException {
        if (KEY_CATALOG.equals(key)) return catalogStore.getAll();
        JSONArray array = new JSONArray(prefs.getString(key, "[]"));
        List<ArtEntry> list = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            JSONObject o = array.optJSONObject(i);
            if (o != null) list.add(ArtEntry.fromJson(o));
        }
        return list;
    }

    private void writeEntries(String key, List<ArtEntry> list) throws JSONException {
        if (KEY_CATALOG.equals(key)) {
            catalogStore.replaceAll(list);
            refreshCatalogCounters();
            return;
        }
        JSONArray array = new JSONArray();
        for (ArtEntry e : list) array.put(e.toJson());
        prefs.edit().putString(key, array.toString()).apply();
    }

    private List<ArtEntry> uniqueById(List<ArtEntry> list) {
        return mergeEquivalentEntries(list, false);
    }

    private int indexOf(List<ArtEntry> list, String qid) {
        if (qid == null) return -1;
        for (int i = 0; i < list.size(); i++) if (qid.equals(list.get(i).qid)) return i;
        return -1;
    }

    private Set<String> identitySet(List<ArtEntry> list) {
        Set<String> set = new HashSet<>();
        for (ArtEntry e : list) if (e != null) set.add(e.canonicalKey());
        return set;
    }

    private Set<String> blockingIdentitySet(List<ArtEntry> list) {
        Set<String> set = new HashSet<>();
        for (ArtEntry e : list) set.addAll(identityKeys(e, true));
        return set;
    }

    private boolean isBlockedBy(Set<String> blocked, ArtEntry entry) {
        if (blocked == null || entry == null) return false;
        for (String key : identityKeys(entry, true)) if (blocked.contains(key)) return true;
        return false;
    }

    private boolean equivalentByAnyIdentity(ArtEntry a, ArtEntry b) {
        if (a == null || b == null) return false;
        Set<String> keys = identityKeys(a, true);
        for (String key : identityKeys(b, true)) if (keys.contains(key)) return true;
        return false;
    }

    private Set<String> identityKeys(ArtEntry e, boolean includeTitleArtist) {
        Set<String> keys = new HashSet<>();
        if (e == null) return keys;
        String canonical = safe(e.canonicalKey());
        if (includeTitleArtist && !canonical.isEmpty()) keys.add(canonical);
        String qid = safe(e.qid).toUpperCase(Locale.ROOT);
        if (qid.matches("Q\\d+")) keys.add("qid:" + qid);
        String article = normalizeComparableUrl(e.sourceUrl);
        if (!article.isEmpty() && article.contains("/wiki/")) keys.add("article:" + article);
        String image = normalizeComparableUrl(e.imageUrl);
        if (!image.isEmpty()) keys.add("image:" + image);
        String original = normalizeComparableUrl(e.originalImageUrl);
        if (!original.isEmpty()) keys.add("image:" + original);
        String local = safe(e.localPath);
        if (!local.isEmpty()) keys.add("file:" + (includeTitleArtist ? local.toLowerCase(Locale.ROOT) : local));
        if (!includeTitleArtist && keys.isEmpty()) {
            if (canonical.startsWith("wiki:")) keys.add(canonical);
            else if (!qid.isEmpty() && !qid.startsWith("LOCAL:")) keys.add("id:" + qid);
        }
        if (includeTitleArtist) {
            // Автор + название используются только как последний запасной ключ.
            // При наличии QID, точной статьи или изображения одинаковые названия
            // могут относиться к разным самостоятельным версиям произведения.
            boolean hasStrongIdentity = qid.matches("Q\\d+")
                    || (!article.isEmpty() && article.contains("/wiki/"))
                    || !image.isEmpty() || !original.isEmpty() || !local.isEmpty();
            if (!hasStrongIdentity) {
                String artist = normalizeForMatch(e.artist);
                String title = normalizeForMatch(ArtEntry.titleForWidget(e.title));
                if (!artist.isEmpty() && !ArtEntry.isUnknownArtist(artist) && !title.isEmpty()) {
                    keys.add("meta:" + artist + "|" + title);
                }
            }
        }
        return keys;
    }

    private String cacheIdentityKey(ArtEntry e) {
        if (e == null) return "";
        String original = normalizeComparableUrl(e.originalImageUrl);
        if (!original.isEmpty()) return "image:" + original;
        String image = normalizeComparableUrl(e.imageUrl);
        if (!image.isEmpty()) return "image:" + image;
        String article = normalizeComparableUrl(e.sourceUrl);
        if (!article.isEmpty() && article.contains("/wiki/")) return "article:" + article;
        String canonical = e.canonicalKey();
        return canonical.startsWith("meta:") && !safe(e.localPath).isEmpty() ? "file:" + e.localPath : canonical;
    }

    private String normalizeComparableUrl(String value) {
        String s = safe(value).trim();
        if (s.isEmpty()) return "";
        int hash = s.indexOf('#');
        if (hash >= 0) s = s.substring(0, hash);
        int query = s.indexOf('?');
        if (query >= 0) s = s.substring(0, query);
        try { s = URLDecoder.decode(s, "UTF-8"); } catch (Exception ignored) { }
        return s.replace("http://", "https://").replace('_', ' ').toLowerCase(Locale.ROOT);
    }

    private int indexOfEquivalent(List<ArtEntry> list, ArtEntry entry) {
        if (entry == null) return -1;
        for (int i = 0; i < list.size(); i++) if (equivalentByAnyIdentity(list.get(i), entry)) return i;
        return -1;
    }

    private Set<String> idSet(List<ArtEntry> list) {
        Set<String> set = new HashSet<>();
        for (ArtEntry e : list) set.add(e.qid);
        return set;
    }

    private int countFiles(List<ArtEntry> history) {
        Set<String> paths = new HashSet<>();
        for (ArtEntry e : history) if (fileExists(e.localPath)) paths.add(e.localPath);
        return paths.size();
    }

    private String pageTitleFromArticle(String articleUrl, String fallback) {
        try {
            if (articleUrl != null && articleUrl.contains("/wiki/")) {
                String part = articleUrl.substring(articleUrl.indexOf("/wiki/") + 6);
                return URLDecoder.decode(part, "UTF-8").replace('_', ' ');
            }
        } catch (Exception ignored) { }
        return fallback;
    }

    private String bindingValue(JSONObject binding, String key) {
        JSONObject o = binding.optJSONObject(key);
        return o == null ? "" : o.optString("value", "").trim();
    }

    private Set<String> getTemporarilyUnavailableIdentities() {
        Set<String> out = new HashSet<>();
        synchronized (DATA_LOCK) {
            try {
                JSONObject map = new JSONObject(prefs.getString(KEY_UNAVAILABLE_UNTIL, "{}"));
                JSONObject cleaned = new JSONObject();
                long now = System.currentTimeMillis();
                java.util.Iterator<String> keys = map.keys();
                while (keys.hasNext()) {
                    String key = keys.next();
                    long until = map.optLong(key, 0L);
                    if (until > now) {
                        out.add(key);
                        cleaned.put(key, until);
                    }
                }
                if (cleaned.length() != map.length()) {
                    prefs.edit().putString(KEY_UNAVAILABLE_UNTIL, cleaned.toString()).apply();
                }
            } catch (Exception ignored) { }
        }
        return out;
    }

    private Set<String> readStringArraySet(String key) {
        Set<String> out = new HashSet<>();
        try {
            JSONArray array = new JSONArray(prefs.getString(key, "[]"));
            for (int i = 0; i < array.length(); i++) {
                String value = array.optString(i, "").trim();
                if (!value.isEmpty()) out.add(value);
            }
        } catch (Exception ignored) { }
        return out;
    }

    private void writeStringArraySet(String key, Set<String> values) {
        JSONArray array = new JSONArray();
        if (values != null) for (String value : values) if (value != null && !value.trim().isEmpty()) array.put(value);
        prefs.edit().putString(key, array.toString()).apply();
    }

    private String qidFromUrl(String value) {
        if (value == null) return "";
        int slash = value.lastIndexOf('/');
        String qid = slash >= 0 ? value.substring(slash + 1) : value;
        return qid.matches("Q\\d+") ? qid : "";
    }

    private JSONObject readJson(String url) throws IOException, JSONException {
        return readJson(url, false);
    }

    private JSONObject readJson(String url, boolean quickNetwork) throws IOException, JSONException {
        return new JSONObject(readText(url, quickNetwork));
    }

    private JSONObject readJsonPost(String url, String body, String contentType) throws IOException, JSONException {
        return readJsonPost(url, body, contentType, false);
    }

    private JSONObject readJsonPost(String url, String body, String contentType, boolean quickNetwork) throws IOException, JSONException {
        return new JSONObject(readTextPost(url, body, contentType, quickNetwork));
    }


    private void ensureNetworkAllowedForRequest() throws IOException {
        // Ограничение «Только Wi-Fi» проверяется перед каждым запросом. При обычном
        // режиме не доверяем мгновенному снимку ConnectivityManager: VPN и выход
        // устройства из сна часто дают ложный отрицательный результат.
        if (!isWifiOnly() || isWifiConnected()) return;
        throw new IOException(I18n.t(context,
                "Разрешена загрузка только по Wi-Fi",
                "Downloads are allowed over Wi-Fi only"));
    }

    private String readText(String urlString) throws IOException {
        return readText(urlString, false);
    }

    private String readText(String urlString, boolean quickNetwork) throws IOException {
        ensureNetworkAllowedForRequest();
        IOException last = null;
        int maxAttempts = quickNetwork ? 2 : 3;
        for (int attempt = 0; attempt < maxAttempts; attempt++) {
            HttpURLConnection conn = null;
            try {
                conn = (HttpURLConnection) new URL(urlString).openConnection();
                conn.setRequestMethod("GET");
                conn.setInstanceFollowRedirects(true);
                conn.setRequestProperty("User-Agent", USER_AGENT);
                conn.setRequestProperty("Accept", "application/json,text/plain,*/*");
                conn.setConnectTimeout(quickNetwork ? 9000 : 12000);
                conn.setReadTimeout(quickNetwork ? 16000 : 24000);
                int code = conn.getResponseCode();
                InputStream input = code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream();
                byte[] bytes = input == null ? new byte[0] : readAll(input);
                if (code < 200 || code >= 300) throw httpException(code, conn);
                return new String(bytes, "UTF-8");
            } catch (IOException e) {
                last = e;
                if (!isTransientNetwork(e) || isRateLimit(e) || attempt == maxAttempts - 1) throw friendlyNetworkException(e);
                sleepBeforeRetry(attempt);
            } finally {
                if (conn != null) conn.disconnect();
            }
        }
        throw friendlyNetworkException(last);
    }

    private String readTextPost(String urlString, String body, String contentType) throws IOException {
        return readTextPost(urlString, body, contentType, false);
    }

    private String readTextPost(String urlString, String body, String contentType, boolean quickNetwork) throws IOException {
        ensureNetworkAllowedForRequest();
        IOException last = null;
        byte[] data = body.getBytes("UTF-8");
        int maxAttempts = quickNetwork ? 2 : 3;
        for (int attempt = 0; attempt < maxAttempts; attempt++) {
            HttpURLConnection conn = null;
            try {
                conn = (HttpURLConnection) new URL(urlString).openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setInstanceFollowRedirects(true);
                conn.setRequestProperty("User-Agent", USER_AGENT);
                conn.setRequestProperty("Accept", "application/sparql-results+json,application/json");
                conn.setRequestProperty("Content-Type", contentType);
                conn.setConnectTimeout(quickNetwork ? 12000 : 15000);
                conn.setReadTimeout(quickNetwork ? 30000 : 45000);
                try (OutputStream out = conn.getOutputStream()) { out.write(data); }
                int code = conn.getResponseCode();
                InputStream input = code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream();
                byte[] bytes = input == null ? new byte[0] : readAll(input);
                if (code < 200 || code >= 300) throw httpException(code, conn);
                return new String(bytes, "UTF-8");
            } catch (IOException e) {
                last = e;
                if (!isTransientNetwork(e) || isRateLimit(e) || attempt == maxAttempts - 1) throw friendlyNetworkException(e);
                sleepBeforeRetry(attempt);
            } finally {
                if (conn != null) conn.disconnect();
            }
        }
        throw friendlyNetworkException(last);
    }

    private void downloadFile(String urlString, File outFile) throws IOException {
        downloadFile(urlString, outFile, false);
    }

    private void downloadFile(String urlString, File outFile, boolean quickNetwork) throws IOException {
        ensureNetworkAllowedForRequest();
        IOException last = null;
        File tmp = new File(outFile.getAbsolutePath() + ".part");
        int maxAttempts = quickNetwork ? 2 : 3;
        for (int attempt = 0; attempt < maxAttempts; attempt++) {
            HttpURLConnection conn = null;
            deleteFileQuietly(tmp.getAbsolutePath());
            try {
                conn = (HttpURLConnection) new URL(normalizedImageUrl(urlString)).openConnection();
                conn.setRequestMethod("GET");
                conn.setInstanceFollowRedirects(true);
                conn.setRequestProperty("User-Agent", USER_AGENT);
                conn.setConnectTimeout(quickNetwork ? 9000 : 12000);
                conn.setReadTimeout(quickNetwork ? 22000 : 35000);
                int code = conn.getResponseCode();
                if (code < 200 || code >= 300) throw httpException(code, conn);
                String type = conn.getContentType();
                if (type != null && !type.toLowerCase(Locale.ROOT).startsWith("image/")) {
                    throw new IOException(I18n.t(context, "Сервер вернул не изображение", "The server response was not an image"));
                }
                try (BufferedInputStream in = new BufferedInputStream(conn.getInputStream());
                     BufferedOutputStream out = new BufferedOutputStream(new FileOutputStream(tmp))) {
                    byte[] buffer = new byte[16384];
                    int read;
                    long total = 0;
                    while ((read = in.read(buffer)) != -1) {
                        total += read;
                        if (total > 35L * 1024L * 1024L) throw new IOException(I18n.t(context, "Изображение слишком большое", "The image is too large"));
                        out.write(buffer, 0, read);
                    }
                }
                if (outFile.exists()) outFile.delete();
                if (!tmp.renameTo(outFile)) throw new IOException(I18n.t(context, "Не удалось сохранить изображение", "Could not save the image"));
                return;
            } catch (IOException e) {
                last = e;
                if (!isTransientNetwork(e) || isRateLimit(e) || attempt == maxAttempts - 1) throw friendlyNetworkException(e);
                sleepBeforeRetry(attempt);
            } finally {
                if (conn != null) conn.disconnect();
                if (!outFile.exists()) deleteFileQuietly(tmp.getAbsolutePath());
            }
        }
        throw friendlyNetworkException(last);
    }

    private IOException httpException(int code, HttpURLConnection conn) {
        if (code == 429) {
            String retry = conn == null ? null : conn.getHeaderField("Retry-After");
            String suffix = retry == null ? "" : I18n.t(context, " (через " + retry + " с)", " (retry after " + retry + " s)");
            return new IOException(I18n.t(context,
                    "Слишком частые запросы. Повторите позже",
                    "Too many requests. Try again later") + suffix);
        }
        if (code == 404) return new IOException(I18n.t(context,
                "Изображение или статья не найдены",
                "Image or article not found"));
        if (code >= 500) return new IOException(I18n.t(context,
                "Сервис временно недоступен",
                "The service is temporarily unavailable"));
        return new IOException(I18n.t(context, "Ошибка сети: HTTP ", "Network error: HTTP ") + code);
    }

    private boolean isTransientNetwork(IOException e) {
        if (e == null) return false;
        if (e instanceof UnknownHostException || e instanceof SocketTimeoutException || e instanceof ConnectException) return true;
        String msg = e.getMessage() == null ? "" : e.getMessage().toLowerCase(Locale.ROOT);
        return msg.contains("timeout") || msg.contains("timed out") || msg.contains("unable to resolve host")
                || msg.contains("no address associated") || msg.contains("connection reset")
                || msg.contains("connection refused") || msg.contains("сервис временно недоступен")
                || msg.contains("service is temporarily unavailable");
    }

    private IOException friendlyNetworkException(IOException e) {
        if (e == null) return new IOException(I18n.t(context,
                "Не удалось выполнить сетевой запрос",
                "The network request could not be completed"));
        if (isRateLimit(e)) return e;
        if (e instanceof UnknownHostException) return new IOException(I18n.t(context,
                "Нет подключения к интернету или DNS временно недоступен",
                "No internet connection or DNS is temporarily unavailable"));
        if (e instanceof SocketTimeoutException) return new IOException(I18n.t(context,
                "Сервер не ответил вовремя. Повторите позже",
                "The server did not respond in time. Try again later"));
        String msg = e.getMessage() == null ? "" : e.getMessage();
        String lower = msg.toLowerCase(Locale.ROOT);
        if (lower.contains("unable to resolve host") || lower.contains("no address associated")) {
            return new IOException(I18n.t(context,
                    "Нет подключения к интернету или DNS временно недоступен",
                    "No internet connection or DNS is temporarily unavailable"));
        }
        if (lower.contains("timeout") || lower.contains("timed out")) {
            return new IOException(I18n.t(context,
                    "Сервер не ответил вовремя. Повторите позже",
                    "The server did not respond in time. Try again later"));
        }
        return e;
    }

    private void sleepBeforeRetry(int attempt) throws IOException {
        long delay = attempt == 0 ? 1500L : 4500L;
        try {
            Thread.sleep(delay);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IOException(I18n.t(context, "Операция отменена", "The operation was cancelled"));
        }
    }

    private byte[] readAll(InputStream input) throws IOException {
        try (BufferedInputStream in = new BufferedInputStream(input);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
            return out.toByteArray();
        }
    }

    private boolean hasNetwork() {
        try {
            ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return true;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Network[] networks = cm.getAllNetworks();
                if (networks == null || networks.length == 0) return false;
                for (Network network : networks) {
                    NetworkCapabilities capabilities = cm.getNetworkCapabilities(network);
                    if (capabilities != null
                            && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                        return true;
                    }
                }
                return false;
            }
            NetworkInfo info = cm.getActiveNetworkInfo();
            return info != null && info.isConnected();
        } catch (Exception e) {
            // Не запрещаем сеть из-за сбоя диагностического API.
            return true;
        }
    }

    private boolean isWifiConnected() {
        try {
            ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return false;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                // Активной сетью при включённом VPN обычно является VPN. Проверяем
                // все сети, чтобы не потерять лежащий под ним Wi-Fi-транспорт.
                Network[] networks = cm.getAllNetworks();
                if (networks == null) return false;
                for (Network network : networks) {
                    NetworkCapabilities capabilities = cm.getNetworkCapabilities(network);
                    if (capabilities != null
                            && capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
                        return true;
                    }
                }
                return false;
            }
            NetworkInfo info = cm.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
            return info != null && info.isConnected();
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isRateLimit(Exception e) {
        return e != null && e.getMessage() != null && (e.getMessage().contains("Слишком частые запросы") || e.getMessage().contains("Too many requests"));
    }

    private String friendlyMessage(Exception e) {
        String msg = e == null ? I18n.t(context, "Неизвестная ошибка", "Unknown error") : e.getMessage();
        if (msg == null || msg.trim().isEmpty()) return I18n.t(context,
                "Не удалось загрузить изображение", "Could not download the image");
        if (LanguageManager.isEnglish(context)) {
            if (msg.equals("Загруженный файл не распознан как изображение")) msg = "The downloaded file was not recognized as an image";
            else if (msg.equals("Изображение имеет неподходящие пропорции")) msg = "The image has unsupported proportions";
            else if (msg.equals("Не удалось обработать изображение")) msg = "Could not process the image";
            else if (msg.equals("Не удалось сохранить обработанное изображение")) msg = "Could not save the processed image";
            else if (msg.equals("Не удалось сохранить изображение")) msg = "Could not save the image";
            else if (msg.equals("Стартовый каталог пуст")) msg = "The starter catalog is empty";
            else if (msg.equals("Нет стартовых изображений")) msg = "No starter images are available";
            else if (msg.equals("Не удалось создать папку стартового кэша")) msg = "Could not create the starter cache folder";
        }
        if (msg.length() > 220) return msg.substring(0, 220).trim() + "…";
        return msg;
    }

    private boolean fileExists(String path) {
        if (path == null || path.trim().isEmpty()) return false;
        File f = new File(path);
        return f.exists() && f.length() > 0;
    }

    private void deleteFileQuietly(String path) {
        try {
            if (path != null && !path.trim().isEmpty()) new File(path).delete();
        } catch (Exception ignored) { }
    }

    private void clearDirectory(File dir) {
        try {
            File[] files = dir.listFiles();
            if (files != null) for (File f : files) f.delete();
        } catch (Exception ignored) { }
    }

    private String normalizedImageUrl(String value) {
        String s = safe(value);
        if (s.startsWith("http://")) s = "https://" + s.substring(7);
        if (s.contains("/wiki/Special:FilePath/") && !s.contains("?")) s += "?width=1600";
        return s;
    }

    private String safeFileName(String value) {
        String s = safe(value).replaceAll("[^A-Za-z0-9._-]", "_");
        return s.isEmpty() ? "art" : s;
    }

    private String urlEncode(String value) throws IOException {
        return URLEncoder.encode(value, "UTF-8");
    }

    private String encodePath(String value) throws IOException {
        return URLEncoder.encode(value, "UTF-8").replace("+", "%20");
    }

    private String safe(String value) {
        return value == null ? "" : value.replace('\n', ' ').replace('\r', ' ').trim();
    }


    private void updateStatsLocked(List<ArtEntry> history) {
        Set<String> paths = new HashSet<>();
        for (ArtEntry entry : history) {
            if (fileExists(entry.localPath)) paths.add(entry.localPath);
        }
        try {
            for (String key : new String[]{KEY_CACHE_INDEX, KEY_FAVORITES}) {
                for (ArtEntry entry : readEntries(key)) {
                    if (fileExists(entry.localPath)) paths.add(entry.localPath);
                }
            }
            ArtEntry current = getCurrent();
            if (current != null && fileExists(current.localPath)) paths.add(current.localPath);
        } catch (Exception ignored) { }
        prefs.edit().putInt(KEY_HISTORY_COUNT, history.size())
                .putInt(KEY_CACHE_COUNT, paths.size()).apply();
    }

    private void refreshCurrentFromHistoryLocked(List<ArtEntry> history) {
        try {
            int index = prefs.getInt(KEY_INDEX, -1);
            if (index >= 0 && index < history.size()) {
                prefs.edit().putString(KEY_CURRENT, history.get(index).toJson().toString()).apply();
            } else {
                prefs.edit().remove(KEY_CURRENT).apply();
            }
        } catch (Exception ignored) { }
    }

    private static class LinkedUniqueMap {
        private final Map<String, ArtEntry> map = new java.util.LinkedHashMap<>();
        void putIfAbsent(String key, ArtEntry value) { if (!map.containsKey(key)) map.put(key, value); }
        List<ArtEntry> values() { return new ArrayList<>(map.values()); }
    }
}
