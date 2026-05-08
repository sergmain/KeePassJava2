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
package org.linguafranca.pwdb.kdbx.database;

import java.io.InputStream;
import java.io.PrintStream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.linguafranca.pwdb.Entry;
import org.linguafranca.pwdb.KdbConsts;
import org.linguafranca.pwdb.Visitor;
import org.linguafranca.pwdb.format.KdbxCredentials;
import org.linguafranca.pwdb.kdbx.jackson.KdbxDatabase;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.parallel.ExecutionMode.CONCURRENT;
import static org.linguafranca.util.TestUtil.getTestPrintStream;

@Execution(CONCURRENT)
public class KdbxDatabaseLoadTest {
    
    @Test
    public void loadXml() throws Exception {
        PrintStream printStream = getTestPrintStream();
        KdbxDatabase database;
        try (InputStream inputStream = KdbxDatabaseLoadTest.class.getResourceAsStream("/ExampleDatabase.xml")) {
            assertNotNull(inputStream);
            database = KdbxDatabase.loadXml(inputStream);
        }
        database.visit(new Visitor.Print(printStream));
    }
    @Test
    public void loadKdbx() throws Exception {
        PrintStream printStream = getTestPrintStream();
        KdbxDatabase database;
        try (InputStream inputStream = KdbxDatabaseLoadTest.class.getResourceAsStream("/test123.kdbx")) {
            assertNotNull(inputStream);
            database = KdbxDatabase.load(new KdbxCredentials(KdbConsts.PASSWORD_BYTES), inputStream);
        }
        database.visit(new Visitor.Print(printStream));
    }

    @Test
    public void loadKdbxV4() throws Exception {
        PrintStream printStream = getTestPrintStream();
        KdbxDatabase database;
        try (InputStream inputStream = KdbxDatabaseLoadTest.class.getResourceAsStream("/V4-AES-Argon2.kdbx")) {
            assertNotNull(inputStream);
            database = KdbxDatabase.load(new KdbxCredentials(KdbConsts.PASSWORD_BYTES), inputStream);
        }
        database.visit(new Visitor.Print(printStream));
        // test what happens to dates in V4
        database.visit(new Visitor.Default(){
            @Override
            public void visit(Entry entry) {
                printStream.println(entry.getCreationTime());
            }
        });
    }

    @Test
    public void emptyDb() throws Exception {
        PrintStream printStream = getTestPrintStream();
        KdbxDatabase database = new KdbxDatabase();
        printStream.println(database.getDescription());
    }

    @Test
    public void dbWithDeleted() throws Exception {
        PrintStream printStream = getTestPrintStream();
        KdbxDatabase database;
        try (InputStream inputStream = KdbxDatabaseLoadTest.class.getResourceAsStream("/testDeleted.kdbx")) {
            assertNotNull(inputStream);
            database = KdbxDatabase.load(new KdbxCredentials(KdbConsts.PASSWORD_BYTES), inputStream);
        }
        database.visit(new Visitor.Print(printStream));
     }

}
