/*
 * checksum-maven-plugin - http://checksum-maven-plugin.nicoulaj.net
 * Copyright © 2010-2021 checksum-maven-plugin contributors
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

import io.github.nicoulaj.maven.plugins.checksum.digest.DigesterFactory;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;

import java.security.NoSuchAlgorithmException;

/**
 * Miscellaneous tests for the {@link io.github.nicoulaj.maven.plugins.checksum.digest.DigesterFactory} class.
 *
 * @author <a href="mailto:julien.nicoulaud@gmail.com">Julien Nicoulaud</a>
 * @see io.github.nicoulaj.maven.plugins.checksum.digest.DigesterFactory
 * @since 1.0
 * @version $Id: $Id
 */
public class ChecksumFactoryTest
{
    /**
     * Rule used to specify per-test expected exceptions.
     */
    @Rule
    public ExpectedException exception = ExpectedException.none();

    /**
     * Assert a {@link java.security.NoSuchAlgorithmException} is thrown when trying get the {@link
     * io.github.nicoulaj.maven.plugins.checksum.digest.FileDigester} for an unknown algorithm.
     *
     * @throws java.security.NoSuchAlgorithmException
     *          should never happen.
     * @since 1.11
     */
    @Test
    public void testNoSuchAlgorithmExceptionThrownOnInvalidAlgorithm()
        throws NoSuchAlgorithmException
    {
        exception.expect( NoSuchAlgorithmException.class );
        DigesterFactory.getInstance().getFileDigester( "SHA-666" );
    }
}
