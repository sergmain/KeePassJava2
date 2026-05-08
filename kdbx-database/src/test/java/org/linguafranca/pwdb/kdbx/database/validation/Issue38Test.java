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

package org.linguafranca.pwdb.kdbx.database.validation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.linguafranca.pwdb.Entry;
import org.linguafranca.pwdb.format.KdbxCredentials;
import org.linguafranca.pwdb.kdbx.jackson.KdbxDatabase;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.parallel.ExecutionMode.CONCURRENT;
import static org.linguafranca.util.TestUtil.getTestPrintStream;

/**
 * Bug report on GitHub, the Keyfile is Version 2 (Hex)
 */
@Execution(CONCURRENT)
public class Issue38Test {

    @Test
    public void testV2Keyfile() throws IOException {
        PrintStream printStream = getTestPrintStream();

        KdbxDatabase database;
        try (InputStream databaseStream = Issue38Test.class.getResourceAsStream("/issue-38/Database.kdbx")) {
            KdbxCredentials creds;
            try (InputStream keyStream = Issue38Test.class.getResourceAsStream("/issue-38/Database.keyx")) {
                assertNotNull(keyStream);
                creds = new KdbxCredentials("MyPassword".getBytes(), keyStream);
            }
            assertNotNull(databaseStream);
            database = KdbxDatabase.load(creds, databaseStream);
        }
        List<? extends Entry> entries = database.findEntries("Sample Entry");
        Entry entry = entries.get(0);
        printStream.println(entry.getTitle());
    }
}
