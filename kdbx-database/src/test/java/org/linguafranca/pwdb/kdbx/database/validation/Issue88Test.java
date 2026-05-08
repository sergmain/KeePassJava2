package org.linguafranca.pwdb.kdbx.database.validation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.Execution;
import org.linguafranca.pwdb.KdbConsts;
import org.linguafranca.pwdb.format.KdbxCredentials;
import org.linguafranca.pwdb.format.KdbxHeader;
import org.linguafranca.pwdb.format.KdbxSerializer;
import org.linguafranca.pwdb.kdbx.jackson.KdbxDatabase;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.parallel.ExecutionMode.CONCURRENT;
import static org.linguafranca.pwdb.kdbx.jackson.util.Util.streamToString;

/**
 * Review Issue-88 <a href="https://github.com/jorabin/KeePassJava2/issues/88">...</a>
 */
@Execution(CONCURRENT)
public class Issue88Test {

    public static final String TEST_RESOURCE1 = "/issue-88/newDb-123.kdbx";
    public static final KdbxCredentials CREDENTIALS1 = new KdbxCredentials(KdbConsts.PASSWORD_BYTES);
    public static final String TEST_OUTPUT_ISSUE_88_KDBX = "Issue88.kdbx";

    @Test
    public void testDefaultAutoType(@TempDir Path tempPath) throws IOException {
        KdbxDatabase database;
        try (InputStream inputStream = Issue88Test.class.getResourceAsStream(TEST_RESOURCE1)) {
            assertNotNull(inputStream);
            database = KdbxDatabase.load(CREDENTIALS1, inputStream);
        }

        Path path = tempPath.resolve(TEST_OUTPUT_ISSUE_88_KDBX);
        try (OutputStream outputStream = Files.newOutputStream(path)) {
            database.save(CREDENTIALS1, outputStream);
        }

        // output the XML of the file we just saved, to check that the empty element is serialized
        try (InputStream is = Files.newInputStream(path);
             InputStream ss = KdbxSerializer.createUnencryptedInputStream(CREDENTIALS1, new KdbxHeader(), is)) {
            System.out.println(streamToString(ss));
            System.out.println();
            System.out.flush();
        }
    }
}