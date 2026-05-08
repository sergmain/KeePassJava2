/*
 * Copyright (c) 2025. Jo Rabin
 * Copyright (c) 2026. Sergio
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
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.Execution;
import org.linguafranca.pwdb.Credentials;
import org.linguafranca.pwdb.KdbConsts;
import org.linguafranca.pwdb.StreamFormat;
import org.linguafranca.pwdb.format.Helpers;
import org.linguafranca.pwdb.format.KdbxCredentials;
import org.linguafranca.pwdb.kdbx.jackson.KdbxDatabase;
import org.linguafranca.pwdb.kdbx.jackson.util.Util;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.parallel.ExecutionMode.CONCURRENT;

/**
 * Review  <a href="https://github.com/jorabin/KeePassJava2/issues/33">Issue-33</a>
 */
@Execution(CONCURRENT)
public class Issue33Test {

    public static final String TEST_RESOURCE = "/V4-AES-Argon2-CustomIcon.kdbx";
    public static final KdbxCredentials CREDENTIALS = new KdbxCredentials(KdbConsts.PASSWORD_BYTES);


    public static void listXml(Path tempPath) throws IOException {
        final Path TEST_XML_FILE = tempPath.resolve("Issue33Source.xml");

        if (System.out==null) {
            throw new IllegalStateException("(System.out==null)");
        }
        PrintWriter printWriter = new PrintWriter(System.out);
        Util.listXml(TEST_RESOURCE, CREDENTIALS, printWriter);
        Helpers.isV4.set(true);
    }

    @Test
    public void testJacksonDatabase(@TempDir Path tempPath) throws IOException {
        listXml(tempPath);

        KdbxDatabase database;
        try (InputStream inputStream = Issue33Test.class.getResourceAsStream(TEST_RESOURCE)) {
            assertNotNull(inputStream);
            database = KdbxDatabase.load(CREDENTIALS, inputStream);
        }
        try (OutputStream outputStream = Files.newOutputStream(tempPath.resolve("Issue33Jackson.xml"))) {
            database.save(new StreamFormat.None(), new Credentials.None(), outputStream);
        }
    }
}
