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

package org.linguafranca.pwdb.basic;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.Execution;
import org.linguafranca.pwdb.Database;
import org.linguafranca.pwdb.KdbConsts;
import org.linguafranca.pwdb.format.KdbxCredentials;
import org.linguafranca.pwdb.format.KdbxHeader;
import org.linguafranca.pwdb.format.KdbxSerializer;
import org.linguafranca.pwdb.format.KdbxStreamFormat;
import org.linguafranca.pwdb.test.DatabaseTestBase;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.parallel.ExecutionMode.CONCURRENT;
import static org.linguafranca.pwdb.Entry.STANDARD_PROPERTY_NAME.*;

@Execution(CONCURRENT)
public class BasicDatabaseKdbxTest {

    private static final Supplier<DatabaseTestBase> dbFunc = ()-> new DatabaseTestBase(BasicDatabase::new,
            (_, inputStream) ->
                    new BasicDatabaseSerializer.Xml().loadNx(inputStream),
            (database, _, outputStream) ->
                    new BasicDatabaseSerializer.Xml().saveNx((BasicDatabase) database, outputStream),
            (_) -> null);

    @Test
    public void testKdbx(@TempDir Path tempPath) throws IOException {
        DatabaseTestBase databaseTestBase = BasicDatabaseKdbxTest.dbFunc.get();
        Database db = databaseTestBase.database;
        db.setName("test");
        db.getRootGroup().addEntry("test")
                .addProperty(PASSWORD,"password")
                .addProperty(URL,"http://example.com")
                .addProperty(USER_NAME,"user");

        Path dbPath = tempPath.resolve("test.kdbx");
        db.save(new KdbxStreamFormat(), new KdbxCredentials(KdbConsts.PASSWORD_BYTES), Files.newOutputStream(dbPath));

        KdbxHeader header = new KdbxHeader();
        InputStream unencryptedInputStream = KdbxSerializer.createUnencryptedInputStream(new KdbxCredentials(KdbConsts.PASSWORD_BYTES),
                header, Files.newInputStream(dbPath));

        BasicDatabaseSerializer.Xml xml = new BasicDatabaseSerializer.Xml(header.getInnerStreamEncryptor());
        Database db2 = xml.load(unencryptedInputStream);
        assertEquals(db.getName(), db2.getName());
        assertEquals(db2.getRootGroup().findEntries(e -> true, true).size(), db.getRootGroup().findEntries(e -> true, true).size());
        assertEquals("password", db2.getRootGroup().findEntries(e -> e.getTitle().equals("test"), true).get(0).getPropertyValue(PASSWORD).getValueAsString());
    }
}
