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

package org.linguafranca.pwdb.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.linguafranca.pwdb.*;

import java.util.List;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;
import static org.linguafranca.pwdb.Entry.STANDARD_PROPERTY_NAME.PASSWORD;
import static org.linguafranca.pwdb.Entry.STANDARD_PROPERTY_NAME.USER_NAME;

public interface ProtectedPropertyTest {

    Supplier<DatabaseTestBase> getDbFunc();

    @Test
    default void testShouldProtect() {
        DatabaseTestBase testBase = getDbFunc().get();

        String propertyName = PASSWORD;
        assertThrows(UnsupportedOperationException.class,
                () -> testBase.getDatabase().setShouldProtect(propertyName, false),
                "By default the ProtectionStrategy should be immutable");
        assertTrue(testBase.getDatabase().shouldProtect(propertyName));
    }

    @Test
    default void testSetShouldProtect() {
        DatabaseTestBase testBase = getDbFunc().get();

        testBase.getDatabase().setPropertyValueStrategy(new PropertyValue.Strategy.MutableProtectionStrategy());
        String propertyName = PASSWORD;
        testBase.getDatabase().setShouldProtect(propertyName, true);
        assertTrue(testBase.getDatabase().shouldProtect(propertyName));

        testBase.getDatabase().setShouldProtect(propertyName, false);
        assertFalse(testBase.getDatabase().shouldProtect(propertyName));
    }

    @Test
    default void testListShouldProtect() {
        DatabaseTestBase testBase = getDbFunc().get();

        testBase.getDatabase().setPropertyValueStrategy(new PropertyValue.Strategy.MutableProtectionStrategy());
        String propertyName1 = PASSWORD;
        String propertyName2 = USER_NAME;
        testBase.getDatabase().setShouldProtect(propertyName1, true);
        testBase.getDatabase().setShouldProtect(propertyName2, true);

        List<String> protectedProperties = testBase.getDatabase().listShouldProtect();
        assertTrue(protectedProperties.contains(propertyName1));
        assertTrue(protectedProperties.contains(propertyName2));
    }

    @Test
    default void testGetPropertyValueStrategy() {
        DatabaseTestBase testBase = getDbFunc().get();

        PropertyValue.Strategy strategy = testBase.getDatabase().getPropertyValueStrategy();
        assertNotNull(strategy);
    }

    @Test
    default void testSetPropertyValueStrategy() {
        DatabaseTestBase testBase = getDbFunc().get();

        PropertyValue.Strategy newStrategy = new PropertyValue.Strategy.Default();
        testBase.getDatabase().setPropertyValueStrategy(newStrategy);
        assertEquals(newStrategy, testBase.getDatabase().getPropertyValueStrategy());
    }

    @Test
    default void testSupportsPropertyValueStrategy() {
        DatabaseTestBase testBase = getDbFunc().get();

        assertTrue(testBase.getDatabase().supportsPropertyValueStrategy());
    }
}