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

import org.junit.jupiter.api.parallel.Execution;
import org.linguafranca.pwdb.test.*;

import java.util.function.Supplier;

import static org.junit.jupiter.api.parallel.ExecutionMode.CONCURRENT;

@Execution(CONCURRENT)
public class BasicDatabaseTest
        implements
            TrivialDatabaseTest,
            GroupsAndEntriesTest,
            RecycleBinTest,
            ProtectedPropertyTest,
            ProtectedPropertyTest2 {

    private static final Supplier<DatabaseTestBase> dbFunc = ()-> new DatabaseTestBase(BasicDatabase::new,
                (_, inputStream) ->
                        new BasicDatabaseSerializer.Xml().loadNx(inputStream),
                (database, _, outputStream) ->
                        new BasicDatabaseSerializer.Xml().saveNx((BasicDatabase) database, outputStream),
                (_) -> null);

    @Override
    public Supplier<DatabaseTestBase> getDbFunc() {
        return dbFunc;
    }
}
