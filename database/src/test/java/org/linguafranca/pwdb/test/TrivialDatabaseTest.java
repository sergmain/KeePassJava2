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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.linguafranca.pwdb.Database;
import org.linguafranca.pwdb.Entry;
import org.linguafranca.pwdb.Group;
import org.linguafranca.pwdb.Icon;

import java.util.UUID;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

public interface TrivialDatabaseTest {

    Supplier<DatabaseTestBase> getDbFunc();

    @Test
    default void testGetRootGroup() {
        DatabaseTestBase  db = getDbFunc().get();
        
        Group root = db.getDatabase().getRootGroup();
        assertNotNull(root);
        assertEquals("Root", root.getName());
    }

    @Test
    default void testNewGroup() {
        DatabaseTestBase  db = getDbFunc().get();

        Group group = db.getDatabase().newGroup();
        assertNotNull(group);
    }

    @Test
    default void testNewEntry() {
        DatabaseTestBase  db = getDbFunc().get();

        Entry entry = db.getDatabase().newEntry();
        assertNotNull(entry);
    }

    @Test
    default void testNewIcon() {
        DatabaseTestBase  db = getDbFunc().get();

        Icon icon = db.getDatabase().newIcon();
        assertNotNull(icon);
    }

    @Test
    default void testNewIconWithInteger() {
        DatabaseTestBase  db = getDbFunc().get();

        Icon icon = db.getDatabase().newIcon(1);
        assertNotNull(icon);
        assertEquals(1, icon.getIndex());
    }

    @Test
    default void testRecycleBin() {
        DatabaseTestBase  db = getDbFunc().get();

        if (db.getDatabase().supportsRecycleBin()) {
            assertTrue(db.getDatabase().isRecycleBinEnabled());
            Group recycleBin = db.getDatabase().getRecycleBin();
            assertNotNull(recycleBin);
        } else {
            assertFalse(db.getDatabase().isRecycleBinEnabled());
            assertThrows(UnsupportedOperationException.class, () -> db.getDatabase().enableRecycleBin(true));
            assertNull(db.getDatabase().getRecycleBin());
        }
    }

    @Test
    default void testGetSetName() {
        DatabaseTestBase  db = getDbFunc().get();

        assertEquals("New Database", db.getDatabase().getName());
        db.getDatabase().setName("Test Database");
        assertEquals("Test Database", db.getDatabase().getName());
    }

    @Test
    default void testGetSetDescription() {
        DatabaseTestBase  db = getDbFunc().get();

        assertNotNull(db.getDatabase().getDescription());
        db.getDatabase().setDescription("Test Description");
        assertEquals("Test Description", db.getDatabase().getDescription());
    }

    @Test
    default void testDeleteEntry() {
        DatabaseTestBase  db = getDbFunc().get();

        Entry entry = db.getDatabase().newEntry();
        db.getDatabase().getRootGroup().addEntry(entry);
        UUID uuid = entry.getUuid();
        assertTrue(db.getDatabase().deleteEntry(uuid));
        assertNull(db.getDatabase().findEntry(uuid));
    }

    @Test
    default void testDeleteGroup() {
        DatabaseTestBase  db = getDbFunc().get();

        Group group = db.getDatabase().newGroup();
        db.getDatabase().getRootGroup().addGroup(group);
        UUID uuid = group.getUuid();
        assertTrue(db.getDatabase().deleteGroup(uuid));
        assertNull(db.getDatabase().findGroup(uuid));
    }

    @Test
    default void testSupportsNonStandardPropertyNames() {
        DatabaseTestBase  db = getDbFunc().get();

        // check standard names are there
        Entry entry = db.getDatabase().newEntry();
        for (String name : Entry.STANDARD_PROPERTY_NAMES) {
            assertNotNull(entry.getProperty(name));
        }
        // add a random property
        if (db.getDatabase().supportsNonStandardPropertyNames()) {
            entry.setProperty("random", "you never know");
            assertEquals("you never know", entry.getProperty("random"));
        } else {
            assertThrows(UnsupportedOperationException.class, () -> entry.setProperty("random", "you never know"));
        }
    }

    @Test
    default void testSupportsBinaryProperties() {
        DatabaseTestBase  db = getDbFunc().get();

        if (db.getDatabase().supportsBinaryProperties()) {
            Entry entry = db.getDatabase().newEntry();
            entry.setBinaryProperty("binary", new byte[]{1, 2, 3});
            assertArrayEquals(new byte[]{1, 2, 3}, entry.getBinaryProperty("binary"));
        } else {
            Entry entry = db.getDatabase().newEntry();
            assertThrows(UnsupportedOperationException.class, () -> entry.setBinaryProperty("binary", new byte[]{1, 2, 3}));
        }
    }
}