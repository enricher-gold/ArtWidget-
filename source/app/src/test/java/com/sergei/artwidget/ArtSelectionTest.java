package com.sergei.artwidget;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class ArtSelectionTest {
    private final List<ArtEntry> catalog = new ArrayList<>();
    private Context context;
    private ArtRepository repo;
    private SharedPreferences prefs;

    @Before public void setUp() throws Exception {
        context = RuntimeEnvironment.getApplication();
        prefs = context.getSharedPreferences(ArtRepository.PREFS, Context.MODE_PRIVATE);
        prefs.edit().clear().commit();
        new File(context.getNoBackupFilesDir(), "artwidget_device_initialized_v14_3").createNewFile();
        repo = new ArtRepository(context) {
            List<ArtEntry> getBundledCatalogEntries() { return catalog; }
            @Override public void initializeStorageInBackground() { }
            @Override public boolean isDownloadNetworkAllowed() { return false; }
        };
    }

    private ArtEntry artwork(String id, String title, String artist, String file,
                             long time, int count, boolean nude) throws Exception {
        String path = "";
        if (!file.isEmpty()) {
            File image = new File(context.getFilesDir(), file);
            Files.write(image.toPath(), new byte[]{42});
            path = image.getPath();
        }
        return new ArtEntry(id, title, artist, "", "", "", "", "", "", "", "en",
                "https://images.example/" + id, "", path, "", "painting", "",
                nude ? "bundled-nsfw" : "", time, time, count, nude);
    }

    private void save(String key, List<ArtEntry> entries) throws Exception {
        JSONArray array = new JSONArray();
        for (ArtEntry entry : entries) array.put(entry.toJson());
        prefs.edit().putString(key, array.toString()).commit();
    }

    private void state(ArtEntry current, List<ArtEntry> history, ArtEntry... cached) throws Exception {
        save("history", history);
        save("cache_index_v12_3_3", Arrays.asList(cached));
        prefs.edit().putString("current_entry_v9", current.toJson().toString())
                .putInt("history_index", history.size() - 1).commit();
    }

    @Test public void cachedAliasOfCurrentCannotWinWithoutADislike() throws Exception {
        ArtEntry current = artwork("Q1", "Canvas", "One", "same.jpg", 10, 1, false);
        ArtEntry alias = artwork("Q2", "Other label", "Two", "same.jpg", 1, 1, false);
        ArtEntry other = artwork("Q3", "Landscape", "Three", "other.jpg", 20, 1, false);
        state(current, Arrays.asList(alias, other, current), current, alias, other);
        assertEquals(other.qid, repo.activateCachedFallbackForAutomaticUpdate().qid);
    }

    @Test public void exhaustedNewWithUnavailableCatalogUsesShownCache() throws Exception {
        ArtEntry current = artwork("Q1", "Current", "One", "current.jpg", 10, 1, true);
        ArtEntry other = artwork("Q2", "Other", "Two", "other.jpg", 9, 1, true);
        state(current, Arrays.asList(other, current), current, other);
        repo.setContentMode(ArtRepository.CONTENT_ADULT_ONLY);
        repo.setOnlyNewMode(true);
        assertEquals(other.qid, repo.fetchNextArtworkForManualRequest().qid);
    }
}
