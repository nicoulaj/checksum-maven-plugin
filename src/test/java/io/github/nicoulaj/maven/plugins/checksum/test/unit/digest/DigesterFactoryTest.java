/*
 * checksum-maven-plugin - https://github.com/nicoulaj/checksum-maven-plugin
 * Copyright © 2010-2026 checksum-maven-plugin contributors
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
 */
package io.github.nicoulaj.maven.plugins.checksum.test.unit.digest;

import io.github.nicoulaj.maven.plugins.checksum.Constants;
import io.github.nicoulaj.maven.plugins.checksum.digest.DigesterFactory;
import io.github.nicoulaj.maven.plugins.checksum.digest.FileDigester;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.FieldSource;

import java.security.NoSuchAlgorithmException;
import java.security.Security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests for {@link DigesterFactory}.
 */
class DigesterFactoryTest
{
    static final String[] ALGORITHMS = Constants.SUPPORTED_ALGORITHMS;

    @ParameterizedTest
    @FieldSource( "ALGORITHMS" )
    void returnsSingletonForAlgorithm( String algorithm )
        throws NoSuchAlgorithmException
    {
        FileDigester digester = DigesterFactory.getInstance().getFileDigester( algorithm );
        assertEquals( algorithm, digester.getAlgorithm() );
        assertSame( digester, DigesterFactory.getInstance().getFileDigester( algorithm ) );
    }

    @Test
    void failsOnUnknownAlgorithm()
    {
        assertThrows( NoSuchAlgorithmException.class,
                      () -> DigesterFactory.getInstance().getFileDigester( "SHA-666" ) );
    }

    @Test
    void doesNotRegisterBouncyCastleInTheJvm()
        throws NoSuchAlgorithmException
    {
        DigesterFactory.getInstance().getFileDigester( "WHIRLPOOL" );
        assertNull( Security.getProvider( "BC" ) );
    }
}
