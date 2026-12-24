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
package io.github.nicoulaj.maven.plugins.checksum.test.unit.execution.target;

import io.github.nicoulaj.maven.plugins.checksum.execution.target.ChecksumFileFormat;
import io.github.nicoulaj.maven.plugins.checksum.execution.target.ExecutionTargetWriteException;
import io.github.nicoulaj.maven.plugins.checksum.execution.target.OneHashPerFileTarget;
import io.github.nicoulaj.maven.plugins.checksum.mojo.ChecksumFile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests for {@link OneHashPerFileTarget} and {@link ChecksumFileFormat}.
 */
class OneHashPerFileTargetTest
{
    @TempDir
    Path directory;

    private String write( ChecksumFileFormat format, String algorithm, String extension, String publishedName )
        throws Exception
    {
        ChecksumFile file = new ChecksumFile( "", directory.resolve( "a.jar" ).toFile(), "jar", null, publishedName );
        new OneHashPerFileTarget( "UTF-8", null, List.of(), format ).write( "abc", file, algorithm );
        return Files.readString( directory.resolve( "a.jar" + extension ) );
    }

    @Test
    void formats()
        throws Exception
    {
        assertEquals( "abc", write( ChecksumFileFormat.PLAIN, "SHA-256", ".sha256", null ) );
        assertEquals( "abc  a.jar\n", write( ChecksumFileFormat.GNU, "SHA-256", ".sha256", null ) );
        assertEquals( "SHA256 (a.jar) = abc\n", write( ChecksumFileFormat.BSD, "SHA-256", ".sha256", null ) );
        assertEquals( "SHA3-256 (a.jar) = abc\n", write( ChecksumFileFormat.BSD, "SHA3-256", ".sha3256", null ) );
    }

    @Test
    void usesPublishedName()
        throws Exception
    {
        assertEquals( "abc  b-1.0.jar\n", write( ChecksumFileFormat.GNU, "SHA-256", ".sha256", "b-1.0.jar" ) );
    }

    @Test
    void replacesLongerExistingFile()
        throws Exception
    {
        Files.writeString( directory.resolve( "a.jar.sha256" ), "a much longer previous content" );
        assertEquals( "abc", write( ChecksumFileFormat.PLAIN, "SHA-256", ".sha256", null ) );
    }

    @Test
    void parsesFormatName()
    {
        assertEquals( ChecksumFileFormat.GNU, ChecksumFileFormat.of( "gnu" ) );
        IllegalArgumentException e =
            assertThrows( IllegalArgumentException.class, () -> ChecksumFileFormat.of( "foo" ) );
        assertEquals( "Unsupported output format 'foo', supported formats are plain, gnu, bsd.", e.getMessage() );
    }

    @Test
    void failsWhenTheFileCanNotBeWritten()
        throws Exception
    {
        Files.createDirectory( directory.resolve( "a.jar.sha256" ) );
        assertThrows( ExecutionTargetWriteException.class,
                      () -> write( ChecksumFileFormat.PLAIN, "SHA-256", ".sha256", null ) );
    }
}
