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

package org.linguafranca.pwdb.kdb;

import org.junit.jupiter.api.parallel.Execution;
import org.linguafranca.pwdb.Database;
import org.linguafranca.pwdb.KdbConsts;
import org.linguafranca.pwdb.Visitor;
import org.linguafranca.pwdb.test.DatabaseTestBase;
import org.linguafranca.pwdb.test.GroupsAndEntriesTest;
import org.junit.jupiter.api.Test;
import org.linguafranca.pwdb.test.Test123Test;

import java.io.IOException;
import java.io.InputStream;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.parallel.ExecutionMode.CONCURRENT;
import static org.linguafranca.util.TestUtil.getTestPrintStream;

/**
 * @author Jo
 */
@Execution(CONCURRENT)
public class KdbDatabaseTest implements GroupsAndEntriesTest, Test123Test {

    public static final Supplier<DatabaseTestBase> kdbxFunc = ()-> new DatabaseTestBase(KdbDatabase::new, KdbDatabase::loadNx, Database::saveNx, KdbCredentials.Password::new);

    public Supplier<DatabaseTestBase> getDbFunc() {
        return kdbxFunc;
    }

    @Override
    public boolean getSkipDateCheck() {
        return true;
    }

    @Override
    public String getFileName(){
        return "test123.kdb";
    }

    @Test
    public void supportedFunctionalityTest(){
        DatabaseTestBase testBase = getDbFunc().get();

        assertFalse(testBase.getDatabase().supportsBinaryProperties());
        assertFalse(testBase.getDatabase().supportsNonStandardPropertyNames());
        assertFalse(testBase.getDatabase().supportsRecycleBin());
        assertFalse(testBase.getDatabase().supportsPropertyValueStrategy());
    }

    @Test
    public void testCreateKdbDatabase() throws Exception {
        Database database;
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream("test123.kdb")) {
            assertNotNull(inputStream);
            database = KdbDatabase.load(new KdbCredentials.Password(KdbConsts.PASSWORD_BYTES), inputStream);
        }
        database.visit(new Visitor.Print(getTestPrintStream()));
    }

    @Test
    public void openKdbWithKeyFile() throws IOException {
        KdbCredentials creds;
        try (InputStream key = getClass().getClassLoader().getResourceAsStream("kdb.key")) {
            assertNotNull(key);
            creds = new KdbCredentials.KeyFile(KdbConsts.PASSWORD_BYTES, key);
        }
        KdbDatabase db;
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("kdbwithkey.kdb")) {
            assertNotNull(is);
            db = KdbDatabase.load(creds, is);
        }
        assertEquals(1, db.getRootGroup().getGroupsCount());
        assertEquals("General", db.getRootGroup().getGroups().get(0).getName());
    }
}
