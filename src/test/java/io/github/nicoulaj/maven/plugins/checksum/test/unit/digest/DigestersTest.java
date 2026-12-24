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
import io.github.nicoulaj.maven.plugins.checksum.digest.DigesterException;
import io.github.nicoulaj.maven.plugins.checksum.digest.DigesterFactory;
import io.github.nicoulaj.maven.plugins.checksum.digest.FileDigester;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.FieldSource;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests for each {@link FileDigester} implementation.
 *
 * <p>When adding an algorithm, generate the reference files with an independent implementation.</p>
 */
class DigestersTest
{
    static final String[] ALGORITHMS = Constants.SUPPORTED_ALGORITHMS;

    private static final Path RESOURCES = Path.of( "src", "test", "resources" );

    @ParameterizedTest
    @FieldSource( "ALGORITHMS" )
    void calculatesTheReferenceDigest( String algorithm )
        throws Exception
    {
        FileDigester digester = DigesterFactory.getInstance().getFileDigester( algorithm );
        assertFalse( digester.getFileExtension().isEmpty() );
        for ( String name : new String[]{ "simple-text-file.txt", "zip-file.zip" } )
        {
            String expected = Files.readString( RESOURCES.resolve( "hashcodes" ).resolve( name + digester.getFileExtension() ) );
            assertEquals( expected, digester.calculate( RESOURCES.resolve( "files" ).resolve( name ).toFile() ), name );
        }
    }

    @ParameterizedTest
    @FieldSource( "ALGORITHMS" )
    void failsOnMissingFile( String algorithm )
        throws Exception
    {
        FileDigester digester = DigesterFactory.getInstance().getFileDigester( algorithm );
        assertThrows( DigesterException.class, () -> digester.calculate( new File( "some/path/that/does/not/exist" ) ) );
    }
}
