/*
 * Copyright (c) 2025. Jo Rabin
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package org.linguafranca.pwdb.test;

import org.apache.commons.io.IOUtils;
import org.junit.jupiter.api.Test;
import org.linguafranca.pwdb.Database;
import org.linguafranca.pwdb.Entry;
import org.linguafranca.pwdb.KdbConsts;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;


public interface BinaryPropertiesTest {

    Supplier<DatabaseTestBase> getDbFunc();

    /**
     * Verify that the database correctly reports that its supports binary attachments - override for
     * databases that don't
     */
    @Test
    default void checkSupported() {
        DatabaseTestBase db = getDbFunc().get();

        Database database = db.getDatabase();
        assertTrue(database.supportsBinaryProperties());
    }

    /**
     * Retrieve and verify attachment "letter J"
     */
    @Test
    default void getBinaryProperty() throws Exception {
        DatabaseTestBase db = getDbFunc().get();

        Entry entry = db.getDatabase().findEntries("Test attachment").get(0);
        byte[] letterJ = entry.getBinaryProperty("letter J.jpeg");
        InputStream testFile = getClass().getClassLoader().getResourceAsStream("letter J.jpeg");
        assert testFile != null;
        byte[] original = IOUtils.toByteArray(testFile);
        assertArrayEquals(original, letterJ);
    }

    /**
     * Retrieve and verify attachment "letter L"
     */
    @Test
    default void getAnotherBinaryProperty() throws Exception {
        DatabaseTestBase db = getDbFunc().get();

        Entry entry = db.getDatabase().findEntries("Test 2 attachment").get(0);
        byte[] letterL = entry.getBinaryProperty("letter L.jpeg");
        InputStream testFile = getClass().getClassLoader().getResourceAsStream("letter L.jpeg");
        assert testFile != null;
        byte[] original = IOUtils.toByteArray(testFile);
        assertArrayEquals(original, letterL);
    }

    /**
     * Add the Letter L to the entry containing letter J
     */
    @Test
    default void setBinaryProperty() throws Exception {
        DatabaseTestBase db = getDbFunc().get();

        InputStream testFile = getClass().getClassLoader().getResourceAsStream("letter L.jpeg");
        assert testFile != null;
        byte[] original = IOUtils.toByteArray(testFile);
        Entry entry = db.getDatabase().findEntries("Test attachment").get(0);
        entry.setBinaryProperty("letter L.jpeg", original);
        byte[] letterL = entry.getBinaryProperty("letter L.jpeg");
        assertArrayEquals(original, letterL);
        assertArrayEquals(new String[]{"letter J.jpeg", "letter L.jpeg"}, entry.getBinaryPropertyNames().toArray());
        assertTrue(db.getDatabase().isDirty());
    }

    /**
     * Verify that the entries have the right attachments
     */
    @Test
    default void getBinaryPropertyNames() {
        DatabaseTestBase db = getDbFunc().get();

        Entry entry = db.getDatabase().findEntries("Test attachment").get(0);
        assertArrayEquals(new String[]{"letter J.jpeg"}, entry.getBinaryPropertyNames().toArray());

        entry = db.getDatabase().findEntries("Test 2 attachment").get(0);
        assertArrayEquals(new String[]{"letter J.jpeg", "letter L.jpeg"}, entry.getBinaryPropertyNames().toArray());
    }

    /**
     * Verify that the binary properties can be added and removed correctly
     */
    @Test
    default void checkAddChangeRemoveBinaryProperty() {
        DatabaseTestBase db = getDbFunc().get();

        byte[] test = new byte[]{0, 1, 2, 3};
        byte[] test2 = new byte[]{3, 2, 1, 0};
        Entry entry = db.getDatabase().findEntries("Test attachment").get(0);
        assertEquals(1, entry.getBinaryPropertyNames().size());
        entry.setBinaryProperty("test", test);
        assertArrayEquals(test, entry.getBinaryProperty("test"));
        entry.setBinaryProperty("test", test2);
        assertArrayEquals(test2, entry.getBinaryProperty("test"));
        // true that property was removed
        assertTrue(entry.removeBinaryProperty("test"));
        // false that same property was removed
        assertFalse(entry.removeBinaryProperty("test"));
        // false that non-existent was removed
        assertFalse(entry.removeBinaryProperty("test-test"));
        // same number of properties as we started with
        assertEquals(1, entry.getBinaryPropertyNames().size());
    }

    /**
     * Checks that a database with binary properties saves and reloads correctly
     */
    @Test
    default void saveAndReloadCheck() throws IOException {
        DatabaseTestBase testBase = getDbFunc().get();

        Path file = Files.createTempFile("test8", "tmp");
        testBase.saveDatabase(testBase.getDatabase(), testBase.getCredentials(KdbConsts.PASSWORD_BYTES), Files.newOutputStream(file));

        Database db = testBase.loadDatabase(testBase.getCredentials(KdbConsts.PASSWORD_BYTES), Files.newInputStream(file));
        Entry newEntry = db.findEntries("Test attachment").get(0);
        assertArrayEquals(new String[]{"letter J.jpeg"}, newEntry.getBinaryPropertyNames().toArray());
        Entry oldEntry = testBase.getDatabase().findEntries("Test attachment").get(0);
        assertArrayEquals(oldEntry.getBinaryProperty("letter J.jpeg"), newEntry.getBinaryProperty("letter J.jpeg"));

        newEntry = db.findEntries("Test 2 attachment").get(0);
        assertArrayEquals(new String[]{"letter J.jpeg", "letter L.jpeg"}, newEntry.getBinaryPropertyNames().toArray());
        oldEntry = testBase.getDatabase().findEntries("Test 2 attachment").get(0);
        assertArrayEquals(oldEntry.getBinaryProperty("letter J.jpeg"), newEntry.getBinaryProperty("letter J.jpeg"));
        assertArrayEquals(oldEntry.getBinaryProperty("letter L.jpeg"), newEntry.getBinaryProperty("letter L.jpeg"));

    }

    /**
     * Checks that a new database can add binary properties saves and reloads correctly
     */
    @Test
    default void createAndSaveCheck() throws IOException {
        DatabaseTestBase testBase = getDbFunc().get();

        Path file = Files.createTempFile("keepass", "tmp");
        Database database1 = testBase.createDatabase();
        Entry entry = database1.newEntry("Test attachment");
        database1.getRootGroup().addEntry(entry);
        InputStream testFile = getClass().getClassLoader().getResourceAsStream("letter J.jpeg");
        assert testFile != null;
        byte[] letterJ = IOUtils.toByteArray(testFile);
        entry.setBinaryProperty("letter J.jpeg", letterJ);
        testBase.saveDatabase(database1, testBase.getCredentials(KdbConsts.PASSWORD_BYTES), Files.newOutputStream(file));

        Database db = testBase.loadDatabase(testBase.getCredentials(KdbConsts.PASSWORD_BYTES), Files.newInputStream(file));
        Entry entry1 = db.findEntries("Test attachment").get(0);
        // just one property
        assertArrayEquals(new String[]{"letter J.jpeg"}, entry1.getBinaryPropertyNames().toArray());
        // content is correct
        assertArrayEquals(letterJ, entry1.getBinaryProperty("letter J.jpeg"));
    }
}
