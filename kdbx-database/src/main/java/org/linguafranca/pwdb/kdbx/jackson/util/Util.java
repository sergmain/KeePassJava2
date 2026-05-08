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

package org.linguafranca.pwdb.kdbx.jackson.util;

import org.apache.commons.io.IOUtils;
import org.linguafranca.pwdb.Credentials;
import org.linguafranca.pwdb.Database;
import org.linguafranca.pwdb.StreamFormat;
import org.linguafranca.pwdb.format.KdbxCredentials;
import org.linguafranca.pwdb.format.KdbxHeader;
import org.linguafranca.pwdb.format.KdbxSerializer;
import org.linguafranca.pwdb.kdbx.jackson.KdbxDatabase;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

@SuppressWarnings("resource")
public class Util {

    List<Class<? extends Database>> implementations = List.of(KdbxDatabase.class);

    @FunctionalInterface
    public interface DatabaseLoader {
        Database load(Credentials c, InputStream i) throws IOException;
    }

    List<DatabaseLoader> dbLoader = List.of(KdbxDatabase::load);

    public static InputStream getDecryptedInputStream (String resourceName, Credentials credentials) throws IOException {
        return getDecryptedInputStream(resourceName, credentials, new KdbxHeader());
    }

    public static InputStream getDecryptedInputStream (String resourceName, Credentials credentials, KdbxHeader header) throws IOException {
        // Don't close inputStream here
        InputStream is = Util.class.getResourceAsStream(resourceName);
        return KdbxSerializer.createUnencryptedInputStream(credentials, header, Objects.requireNonNull(is, ()->"resource: "+resourceName));
    }

    public static String streamToString(InputStream inputStream) throws IOException {
        return IOUtils.toString(inputStream, StandardCharsets.UTF_8);
    }

    /**
     * Example shows how to list XML from a database (but not decrypted passwords)
     */
    public static void listDatabase(String resourceName, Credentials creds, OutputStream outputStream) throws IOException {
        KdbxDatabase database;
        InputStream inputStream = Util.class.getResourceAsStream(resourceName);
        database = KdbxDatabase.load(creds, Objects.requireNonNull(inputStream, ()->"resource: "+resourceName));
        database.save(new StreamFormat.None(), new KdbxCredentials.None(), outputStream);
    }

    /**
     * Example shows how to list XML from a database using specified loader
     */
    public static void listDatabase(DatabaseLoader loader, String resourceName, Credentials creds, OutputStream outputStream) throws IOException {
        Database database;
        InputStream inputStream = Util.class.getResourceAsStream(resourceName);
        database = loader.load(creds, Objects.requireNonNull(inputStream, ()->"resource: "+resourceName));
        database.save(new StreamFormat.None(), new KdbxCredentials.None(), outputStream);
        outputStream.flush();
    }


    /**
     * Example shows how to list the XML of a database in a raw form
     * @param resourceName the name of a resource to find on the classpath
     * @param credentials the credentials for the resource
     * @param printWriter a PrintWriter to list the contents
     */
    public static void listXml(String resourceName, Credentials credentials, PrintWriter printWriter) throws IOException {
        printWriter.println(streamToString(getDecryptedInputStream(resourceName, credentials)));
        printWriter.println();
        printWriter.flush();
    }

    /**
     * Example shows how to list KdbxParameters of a KdbxHeader. You don't need a password as the
     * header is not encrypted. From V4 InnerStream encryption is defined in the Inner Header
     * which is stored encrypted and is not read until the database is read.
     * @param resourceName the name of a resource to find on the classpath
     * @param printWriter a PrintWriter to list the contents
     */
    public static void listKdbxHeaderProperties(String resourceName, PrintWriter printWriter) throws IOException {
        printWriter.format(resourceName + "\n");
        KdbxHeader kdbxHeader = new KdbxHeader();
        try (InputStream is = Util.class.getResourceAsStream(resourceName)) {
            KdbxSerializer.readOuterHeader(Objects.requireNonNull(is, ()->"resource: "+resourceName), kdbxHeader);
        }
        printWriter.format("Version: %d\n", kdbxHeader.getVersion());
        printWriter.format("Cipher Algorithm: %s\n", kdbxHeader.getCipherAlgorithm().getName());
        printWriter.format("Key Derivation Function: %s\n", kdbxHeader.getKeyDerivationFunction().getName());
        String pseName = kdbxHeader.getVersion() == 3 ? kdbxHeader.getProtectedStreamAlgorithm().name() :
                        "Inner Stream Algorithm not in header in V4";
        printWriter.format("Inner Stream Algorithm: %s\n", pseName);
        printWriter.println();
        printWriter.flush();
    }
}
