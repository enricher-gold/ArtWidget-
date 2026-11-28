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
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE, shadows = ArtSelectionTest.NoBackgroundWork.class)
public class ArtSelectionTest {
    @Implements(value = CatalogWorkScheduler.class, isInAndroidSdk = false)
    public static class NoBackgroundWork {
        @Implementation protected static void ensureInitialized(Context context) { }
        @Implementation protected static void schedulePrefetch(Context context) { }
        @Implementation protected static void scheduleNsfwDiscovery(Context context, boolean forceRescan) { }
    }

    private final List<ArtEntry> catalog = new ArrayList<>();
    private boolean networkAllowed;
    private Context context;
    private ArtRepository repo;
    private SharedPreferences prefs;

    @Before public void setUp() throws Exception {
        context = RuntimeEnvironment.getApplication();
        prefs = context.getSharedPreferences(ArtRepository.PREFS, Context.MODE_PRIVATE);
        prefs.edit().clear().commit();
        new File(context.getNoBackupFilesDir(), "artwidget_device_initialized_v14_3").createNewFile();
        repo = new ArtRepository(context) {
            @Override List<ArtEntry> getBundledCatalogEntries() { return catalog; }
            @Override public void initializeStorageInBackground() { }
            @Override public boolean isDownloadNetworkAllowed() { return networkAllowed; }
        };
        Field randomField = ArtRepository.class.getDeclaredField("random");
        randomField.setAccessible(true);
        ((Random) randomField.get(repo)).setSeed(4311L);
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
        ArtEntry previous = repo.activateCachedFallbackForAutomaticUpdate();
        assertEquals(other.qid, previous.qid);
        for (int i = 0; i < 8; i++) {
            repo.setOnlyNewMode(i < 4);
            ArtEntry next = repo.fetchNextArtworkForManualRequest();
            assertNotEquals(previous.localPath, next.localPath);
            previous = next;
        }
    }

    @Test public void exhaustedNewWithUnavailableCatalogUsesShownCache() throws Exception {
        ArtEntry current = artwork("Q1", "Current", "One", "current.jpg", 10, 1, true);
        ArtEntry other = artwork("Q2", "Other", "Two", "other.jpg", 9, 1, true);
        state(current, Arrays.asList(other, current), current, other);
        repo.setContentMode(ArtRepository.CONTENT_ADULT_ONLY);
        repo.setOnlyNewMode(true);
        assertEquals(other.qid, repo.fetchNextArtworkForManualRequest().qid);
    }

    private ArtEntry painting(String id, String title, String artist) {
        return new ArtEntry(id, title, artist, "", "", "", "", "", "painting", "", "",
                1, 1, 0, false);
    }

    private ArtEntry bilingual(String id, String ru, String en, String artistRu, String artistEn) {
        return new ArtEntry(id, ru, artistRu, "", ru, en, artistRu, artistEn, "", "", "ru",
                "", "", "", "", "painting", "", "", 1, 1, 0, false);
    }

    private List<ArtEntry> largePool() {
        List<ArtEntry> pool = new ArrayList<>();
        for (int i = 0; i < 200; i++) pool.add(painting("Q" + (i + 1), "Study " + (i % 29), "Painter " + (i / 10)));
        return pool;
    }

    private ArtEntry choose(List<ArtEntry> pool, List<ArtEntry> history, ArtEntry current) {
        List<ArtEntry> ordered = repo.diverseCandidates(pool, history, current);
        return ordered.isEmpty() ? null : ordered.get(0);
    }

    @Test public void largePoolAvoidsCurrentArtist() {
        List<ArtEntry> pool = largePool();
        ArtEntry current = pool.get(0);
        for (int i = 0; i < 20; i++) {
            assertNotEquals(current.artist, choose(pool, Collections.singletonList(current), current).artist);
        }
    }

    @Test public void fourActualArtistsAreExcludedIncludingLocalizedNames() {
        List<ArtEntry> recent = Arrays.asList(
                bilingual("Q1", "Первый", "First", "Репин", "Repin"),
                painting("Q2", "Второй", "Левитан"), painting("Q3", "Третий", "Айвазовский"),
                painting("Q4", "Четвёртый", "Шишкин"));
        List<ArtEntry> pool = Arrays.asList(painting("Q5", "Пять", "Repin"),
                painting("Q6", "Шесть", "Левитан"), painting("Q7", "Семь", "Айвазовский"),
                painting("Q8", "Восемь", "Шишкин"), painting("Q9", "Девять", "Серов"));
        for (int i = 0; i < 20; i++) assertEquals("Q9", choose(pool, recent, recent.get(3)).qid);
    }

    @Test public void judgmentOfParisUsesBothLocalLanguagesAndSpellings() {
        ArtEntry current = bilingual("Q1", "Суд Париса", "The Judgment of Paris", "Ватто", "Watteau");
        List<ArtEntry> pool = Arrays.asList(painting("Q2", "Суд Париса (картина Рубенса)", "Rubens"),
                painting("Q3", "The Judgment of Paris", "Cranach"), painting("Q4", "Judgement of Paris", "Cézanne"),
                painting("Q5", "Мона Лиза", "Леонардо"), painting("Q6", "Даная", "Тициан"));
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < 40; i++) seen.add(choose(pool, Collections.singletonList(current), current).qid);
        assertEquals(new HashSet<>(Arrays.asList("Q5", "Q6")), seen);
    }

    @Test public void titleWindowExpiresAfterEightActualShowsAndArtistWindowAfterFour() {
        List<ArtEntry> history = new ArrayList<>();
        for (int i = 0; i < 9; i++) history.add(painting("Q" + i, "Subject " + i, "Painter " + i));
        ArtEntry current = history.get(8);
        ArtEntry expired = painting("Q20", "Subject 0", "Painter 4");
        ArtEntry recentSubject = painting("Q21", "Subject 1", "Painter 4");
        ArtEntry recentArtist = painting("Q22", "Subject 0", "Painter 5");
        List<ArtEntry> pool = Arrays.asList(recentSubject, recentArtist, expired);
        for (int i = 0; i < 20; i++) assertSame(expired, choose(pool, history, current));
    }

    @Test public void titleNormalizationHandlesDiacriticsDashesAndPunctuation() {
        ArtEntry current = bilingual("Q1", "Ёлка — этюд", "Danaë", "Один", "One");
        List<ArtEntry> pool = Arrays.asList(painting("Q2", "  елка -  этюд! ", "Two"),
                painting("Q3", "Danae (painting)", "Three"), painting("Q4", "Forest", "Four"));
        for (int i = 0; i < 15; i++) assertEquals("Q4", choose(pool, Arrays.asList(current), current).qid);
    }

    @Test public void currentAndOtherAlwaysReturnsOther() {
        ArtEntry current = painting("Q1", "One", "Painter");
        ArtEntry other = painting("Q2", "Two", "Painter");
        for (int i = 0; i < 32; i++) assertSame(other, choose(Arrays.asList(current, other), Arrays.asList(current), current));
        assertNull(choose(Arrays.asList(current), Arrays.asList(current), current));
    }

    @Test public void relaxesTitleBeforeArtistAndAllowsASingleArtist() {
        ArtEntry current = painting("Q1", "Subject", "One");
        ArtEntry sameTitle = painting("Q2", "Subject", "Two");
        ArtEntry sameArtist = painting("Q3", "Other", "One");
        assertSame(sameTitle, choose(Arrays.asList(sameArtist, sameTitle), Arrays.asList(current), current));
        assertSame(sameArtist, choose(Arrays.asList(current, sameArtist), Arrays.asList(current), current));
    }

    @Test public void unknownArtistsDoNotExcludeOneAnother() {
        String[] unknown = {"Unknown artist", "Автор неизвестен", "Anonymous", ""};
        List<ArtEntry> history = new ArrayList<>(), pool = new ArrayList<>();
        for (int i = 0; i < unknown.length; i++) {
            history.add(painting("Q" + i, "History " + i, unknown[i]));
            pool.add(painting("Q" + (i + 10), "New " + i, unknown[i]));
        }
        pool.add(painting("Q55", "Forest", "Painter"));
        Set<String> selected = new HashSet<>();
        for (int i = 0; i < 100; i++) selected.add(choose(pool, history, history.get(3)).qid);
        assertEquals(pool.size(), selected.size());
    }

    @Test public void onlyNewSelectsUnseenBeforeApplyingDiversity() throws Exception {
        ArtEntry current = artwork("Q1", "Subject", "One", "current", 10, 1, false);
        ArtEntry old = artwork("Q2", "Landscape", "Two", "old", 1, 1, false);
        ArtEntry fresh = artwork("Q3", "Subject", "One", "fresh", 1, 0, false);
        state(current, Arrays.asList(old, current), current, old, fresh);
        repo.setOnlyNewMode(true);
        ArtEntry selected = repo.fetchNextArtworkForManualRequest();
        assertEquals(fresh.qid, selected.qid);
        assertEquals(1, selected.showCount);
    }

    @Test public void exhaustedCacheRotatesAmongAllThreeShownAlternatives() throws Exception {
        ArtEntry current = artwork("Q1", "First", "One", "current", 9, 1, false);
        ArtEntry a = artwork("Q2", "Second", "Two", "a", 1, 1, false);
        ArtEntry b = artwork("Q3", "Third", "Three", "b", 2, 1, false);
        ArtEntry c = artwork("Q4", "Fourth", "Four", "c", 3, 1, false);
        repo.setOnlyNewMode(true);
        Set<String> selected = new HashSet<>();
        for (int i = 0; i < 24; i++) {
            state(current, Arrays.asList(a, b, c, current), current, a, b, c);
            ArtEntry next = repo.activateCachedFallbackForAutomaticUpdate();
            assertEquals(2, next.showCount);
            selected.add(next.qid);
        }
        assertEquals(new HashSet<>(Arrays.asList(a.qid, b.qid, c.qid)), selected);
    }

    @Test public void exhaustedOnlineNudeCatalogUsesOnlyValidNudeCache() throws Exception {
        ArtEntry current = artwork("Q1", "Current", "One", "current", 10, 1, true);
        ArtEntry other = artwork("Q2", "Other", "Two", "other", 4, 1, true);
        ArtEntry general = artwork("Q3", "Forest", "Three", "general", 1, 0, false);
        ArtEntry disliked = artwork("Q4", "Canvas", "Four", "blocked", 2, 0, true);
        ArtEntry missing = artwork("Q5", "Study", "Five", "missing", 1, 0, true);
        ArtEntry empty = artwork("Q6", "Room", "Six", "empty", 1, 0, true);
        Files.delete(new File(missing.localPath).toPath());
        Files.write(new File(empty.localPath).toPath(), new byte[0]);
        save("dislikes_v9", Arrays.asList(disliked));
        state(current, Arrays.asList(other, current), current, other, general, disliked, missing, empty);
        repo.setContentMode(ArtRepository.CONTENT_ADULT_ONLY);
        repo.setOnlyNewMode(true);
        catalog.addAll(Arrays.asList(current, other, general, disliked));
        networkAllowed = true;
        assertEquals(other.qid, repo.fetchNextArtwork().qid);
    }

    @Test public void disablingOnlyNewRestoresTheFullPoolOnTheVeryNextRequest() throws Exception {
        ArtEntry current = artwork("Q1", "First", "One", "one", 2, 1, true);
        ArtEntry other = artwork("Q2", "Second", "Two", "two", 1, 1, true);
        state(current, Arrays.asList(other, current), current, other);
        prefs.edit().putString("catalog_queue_adult_v10", "[\"Q1\"]")
                .putInt("catalog_queue_adult_index_v10", 1).commit();
        repo.setContentMode(ArtRepository.CONTENT_ADULT_ONLY);
        repo.setOnlyNewMode(true);
        ArtEntry fallback = repo.fetchNextArtwork();
        assertEquals(other.qid, fallback.qid);
        ArtEntry old = artwork("Q3", "Third", "Three", "old", 1, 2, true);
        ArtEntry fresh = artwork("Q4", "Fourth", "Two", "fresh", 1, 0, true);
        save("cache_index_v12_3_3", Arrays.asList(current, fallback, old, fresh));
        repo.setOnlyNewMode(false);
        assertEquals(old.qid, repo.fetchNextArtworkForManualRequest().qid);
    }

    @Test public void dislikeExcludesCurrentAndSelectionContinues() throws Exception {
        ArtEntry a = artwork("Q1", "A", "One", "a", 1, 1, false);
        ArtEntry b = artwork("Q2", "B", "Two", "b", 2, 1, false);
        ArtEntry c = artwork("Q3", "C", "Three", "c", 3, 1, false);
        state(a, Arrays.asList(a), a, b, c);
        repo.setOnlyNewMode(false);
        ArtEntry before = repo.fetchNextArtwork();
        assertFalse(repo.sameSelectedArtwork(a, before));
        ArtEntry after = repo.dislikeCurrentAndFetchNext();
        assertTrue(repo.isDisliked(before));
        assertFalse(repo.sameSelectedArtwork(before, after));
        ArtEntry next = repo.fetchNextArtwork();
        assertFalse(repo.sameSelectedArtwork(after, next));
        assertFalse(repo.sameSelectedArtwork(before, next));
    }

    @Test public void legacyFilesWithIdenticalMetadataRemainDistinct() throws Exception {
        ArtEntry a = painting("legacy:1", "Same", "One");
        ArtEntry b = painting("legacy:2", "Same", "One");
        a = a.withLocalPath(artwork("Q10", "A", "One", "legacy-a", 1, 1, false).localPath);
        b = b.withLocalPath(artwork("Q11", "B", "One", "legacy-b", 1, 1, false).localPath);
        state(a, Arrays.asList(b, a), a, b);
        repo.setOnlyNewMode(false);
        assertFalse(repo.sameSelectedArtwork(a, b));
        assertEquals(b.localPath, repo.fetchNextArtworkForManualRequest().localPath);
    }

    @Test public void staleQueueSkipsCurrentAndPreservesOtherSlots() throws Exception {
        ArtEntry current = painting("Q1", "First", "One");
        ArtEntry sameArtist = painting("Q2", "Second", "One");
        ArtEntry preferred = painting("Q3", "Third", "Three");
        state(current, Arrays.asList(current));
        catalog.addAll(Arrays.asList(current, sameArtist, preferred));
        prefs.edit().putString("catalog_queue_filter_v10", "[\"Q1\",\"Q2\",\"Q3\"]").commit();
        Method take = ArtRepository.class.getDeclaredMethod("takeFromQueue", int.class);
        take.setAccessible(true);
        assertEquals(preferred.qid, ((ArtEntry) take.invoke(repo, ArtRepository.CONTENT_FILTER)).qid);
        assertEquals(sameArtist.qid, ((ArtEntry) take.invoke(repo, ArtRepository.CONTENT_FILTER)).qid);
        assertNull(take.invoke(repo, ArtRepository.CONTENT_FILTER));
    }

    @Test public void previouslyShownFilesStayShownAfterTheirHistoryRowsExpire() throws Exception {
        ArtEntry current = artwork("Q1", "Current", "One", "current", 9, 1, false);
        ArtEntry old = artwork("Q2", "Other", "Two", "old", 1, 4, false);
        ArtEntry fresh = artwork("Q3", "Current", "One", "fresh", 5, 0, false);
        state(current, Arrays.asList(current), current, old, fresh);
        repo.setOnlyNewMode(true);
        assertEquals(fresh.qid, repo.fetchNextArtwork().qid);
    }

    @Test public void leavingOnlyNewRebuildsTheCatalogQueueIncludingSeenEntries() throws Exception {
        ArtEntry current = painting("Q1", "First", "One");
        ArtEntry seen = painting("Q2", "Second", "Two");
        ArtEntry fresh = painting("Q3", "Third", "Three");
        state(current, Arrays.asList(seen, current));
        catalog.addAll(Arrays.asList(current, seen, fresh));
        repo.setOnlyNewMode(true);
        prefs.edit().putString("catalog_queue_filter_v10", "[\"Q3\"]")
                .putInt("catalog_queue_filter_index_v10", 1).commit();
        repo.setOnlyNewMode(false);
        Method next = ArtRepository.class.getDeclaredMethod("nextCatalogCandidate");
        next.setAccessible(true);
        assertNotEquals(current.qid, ((ArtEntry) next.invoke(repo)).qid);
        JSONArray queue = new JSONArray(prefs.getString("catalog_queue_filter_v10", "[]"));
        Set<String> ids = new HashSet<>();
        for (int i = 0; i < queue.length(); i++) ids.add(queue.getString(i));
        assertTrue(ids.contains(seen.qid));
        assertTrue(ids.contains(fresh.qid));
    }

    @Test public void thousandConsecutiveSelections() {
        List<ArtEntry> pool = largePool();
        List<ArtEntry> history = new ArrayList<>();
        ArtEntry current = pool.get(0);
        history.add(current);
        int immediateArtist = 0, recentTitle = 0, currentRepeats = 0, empty = 0, levelB = 0, levelC = 0;
        for (int i = 0; i < 1000; i++) {
            ArtEntry selected = choose(pool, history, current);
            if (selected == null) { empty++; continue; }
            if (selected.artist.equals(current.artist)) immediateArtist++;
            if (selected.qid.equals(current.qid)) currentRepeats++;
            boolean artistRepeat = false, titleRepeat = false;
            for (int j = 0; j < history.size(); j++) {
                ArtEntry previous = history.get(history.size() - 1 - j);
                if (j < 4 && previous.artist.equals(selected.artist)) artistRepeat = true;
                if (previous.title.equals(selected.title)) titleRepeat = true;
            }
            if (titleRepeat) recentTitle++;
            if (artistRepeat) levelC++;
            else if (titleRepeat) levelB++;
            history.add(selected);
            if (history.size() > 8) history.remove(0);
            current = selected;
        }
        System.out.printf("1000 selections: immediateArtist=%d recentTitle=%d currentArtwork=%d empty=%d levelB=%d levelC=%d%n",
                immediateArtist, recentTitle, currentRepeats, empty, levelB, levelC);
        assertArrayEquals(new int[6], new int[]{immediateArtist, recentTitle, currentRepeats, empty, levelB, levelC});
    }
}
