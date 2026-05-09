/*
 * Copyright (c) 2025. Jo Rabin
 * Copyright (c) 2025. Sergio Lissner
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

package org.linguafranca.pwdb.kdbx;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.Execution;
import org.linguafranca.pwdb.KdbConsts;
import org.linguafranca.pwdb.format.KdbxCredentials;
import org.linguafranca.pwdb.format.KdbxStreamFormat;
import org.linguafranca.pwdb.kdbx.jackson.KdbxDatabase;
import org.linguafranca.pwdb.security.Encryption;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.parallel.ExecutionMode.CONCURRENT;
import static org.linguafranca.pwdb.kdbx.QuickStart.*;

/**
 * Simple illustration of hooking a SAX parser up to process a KDBX file
 * 
 * @author jo
 */
@Execution(CONCURRENT)
public class SimpleQuickStartTest {

    @Test
    public void canonicalQuickstartTest(@TempDir Path tempPath) throws IOException {
        canonicalQuickStart(tempPath);
    }

    @Test
    public void fluentExampleTest() {
        fluentExample();
    }

    @Test
    public void saveTest(@TempDir Path tempPath) throws IOException {
        saveKdbx(tempPath);
    }

    @Test
    public void loadTest() throws IOException {
        QuickStart.loadKdbx();
    }

    @Test
    public void loadKdbSaveKdbx(@TempDir Path tempPath) throws IOException {
        QuickStart.loadKdbSaveKdbx(tempPath);
    }

    @Test
    public void loadSave(@TempDir Path tempPath) throws IOException {
        Path actualTempPath = Files.createTempDirectory("kbdx-");
        System.out.println("actualTempPath: " + actualTempPath.toAbsolutePath());
        Path path = actualTempPath.resolve("CHACHA-AES-CHACHA.kdbx");

        QuickStart.loadKdbx3SaveKdbx4("/test123.kdbx", KdbConsts.PASSWORD_BYTES, path);

        // load newly created V4 database
        KdbxDatabase db;
        try (InputStream inputStream = Files.newInputStream(path)) {
            db = KdbxDatabase.load(new KdbxCredentials(KdbConsts.PASSWORD_BYTES), inputStream);
        }
        catch (Throwable t) {
            System.out.println(path.toAbsolutePath());
            int _=0;
            throw new RuntimeException(t);
        }
        KdbxStreamFormat streamFormat = (KdbxStreamFormat) db.getStreamFormat();
        assertEquals(4, streamFormat.getStreamConfiguration().getVersion());
        assertEquals(Encryption.Cipher.CHA_CHA_20, streamFormat.getStreamConfiguration().getCipherAlgorithm());
        assertEquals(Encryption.KeyDerivationFunction.ARGON2, streamFormat.getStreamConfiguration().getKeyDerivationFunction());
        assertEquals(Encryption.ProtectedStreamAlgorithm.CHA_CHA_20, streamFormat.getStreamConfiguration().getProtectedStreamAlgorithm());
    }

    @Test
    public void loadSave2(@TempDir Path tempPath) throws IOException {
        Path path = tempPath.resolve("CHACHA-AES-CHACHA.kdbx");

        QuickStart.loadKdbx4SaveKdbx3("/V4-ChaCha20-Argon2-Attachment.kdbx", KdbConsts.PASSWORD_BYTES, path);

        // load newly created V4 database
        KdbxDatabase db;
        try (InputStream inputStream = Files.newInputStream(path)) {
            db = KdbxDatabase.load(new KdbxCredentials(KdbConsts.PASSWORD_BYTES), inputStream);
        }
        KdbxStreamFormat streamFormat = (KdbxStreamFormat) db.getStreamFormat();
        assertEquals(3, streamFormat.getStreamConfiguration().getVersion());
        assertEquals(Encryption.Cipher.AES, streamFormat.getStreamConfiguration().getCipherAlgorithm());
        assertEquals(Encryption.KeyDerivationFunction.AES, streamFormat.getStreamConfiguration().getKeyDerivationFunction());
        assertEquals(Encryption.ProtectedStreamAlgorithm.SALSA_20, streamFormat.getStreamConfiguration().getProtectedStreamAlgorithm());
    }
}
