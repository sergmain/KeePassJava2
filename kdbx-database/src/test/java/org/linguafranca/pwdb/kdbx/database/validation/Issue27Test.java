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

import org.apache.commons.io.IOUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.linguafranca.pwdb.Entry;
import org.linguafranca.pwdb.KdbConsts;
import org.linguafranca.pwdb.format.Helpers;
import org.linguafranca.pwdb.format.KdbxCredentials;
import org.linguafranca.pwdb.format.KdbxHeader;
import org.linguafranca.pwdb.format.KdbxSerializer;
import org.linguafranca.pwdb.kdbx.jackson.KdbxDatabase;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.parallel.ExecutionMode.CONCURRENT;
import static org.linguafranca.util.TestUtil.getTestPrintStream;

@Execution(CONCURRENT)
public class Issue27Test {

    /**
     * Check load of problem file
     */
    @Test
    public void testIssue27() throws IOException {
        PrintStream printStream = getTestPrintStream();

        KdbxDatabase db;
        try (InputStream is = Issue27Test.class.getResourceAsStream("/issue-27/bogus-timestamp2.kdbx")) {
            assertNotNull(is);
            KdbxCredentials creds = new KdbxCredentials("passwordless".getBytes());
            db = KdbxDatabase.load(creds, is);
        }
        List<? extends Entry> entries = db.findEntries("testtitle");

        for (Entry entry: entries) {
            printStream.println(Helpers.fromDateV3(entry.getCreationTime()));
            assertEquals("2021-01-11T09:18:56Z", Helpers.fromDateV3(entry.getCreationTime()));
        }
    }

    /**
     * Verify that V4 dates are still processed correctly
     */
    @Test
    public void testV4Date() throws IOException {
        PrintStream printStream = getTestPrintStream();

        KdbxDatabase db;
        try (InputStream is = Issue27Test.class.getResourceAsStream("/V4-AES-AES.kdbx")) {
            assertNotNull(is);
            KdbxCredentials creds = new KdbxCredentials(KdbConsts.PASSWORD_BYTES);
            db = KdbxDatabase.load(creds, is);
        }
        List<? extends Entry> entries = db.findEntries("Sample Entry #2 - Copy");

        for (Entry entry: entries) {
            printStream.println(Helpers.fromDate(entry.getCreationTime()));
            assertEquals("2018-01-26T13:20:58Z", Helpers.fromDateV3(entry.getCreationTime()));
        }
    }

    @Test
    public void testIssue27XML() throws IOException {
        PrintStream printStream = getTestPrintStream();


        InputStream plainText;
        try (InputStream is = Issue27Test.class.getResourceAsStream("/issue-27/bogus-timestamp2.kdbx")) {
            assertNotNull(is);
            KdbxCredentials creds = new KdbxCredentials("passwordless".getBytes());
            plainText = KdbxSerializer.createUnencryptedInputStream(creds, new KdbxHeader(), is);
            String string =  IOUtils.toString(plainText, StandardCharsets.UTF_8);
            printStream.println(string);
        }
    }
}
