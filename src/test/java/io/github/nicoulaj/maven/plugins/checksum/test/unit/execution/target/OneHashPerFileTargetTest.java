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

import io.github.nicoulaj.maven.plugins.checksum.execution.target.OneHashPerFileTarget;
import io.github.nicoulaj.maven.plugins.checksum.mojo.ChecksumFile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests for {@link OneHashPerFileTarget}.
 */
class OneHashPerFileTargetTest
{
    @TempDir
    Path directory;

    private String write( String algorithm, String extension )
        throws Exception
    {
        ChecksumFile file = new ChecksumFile( "", directory.resolve( "a.jar" ).toFile(), "jar", null );
        new OneHashPerFileTarget( "UTF-8", null, List.of() ).write( "abc", file, algorithm );
        return Files.readString( directory.resolve( "a.jar" + extension ) );
    }

    @Test
    void replacesLongerExistingFile()
        throws Exception
    {
        Files.writeString( directory.resolve( "a.jar.sha256" ), "a much longer previous content" );
        assertEquals( "abc", write( "SHA-256", ".sha256" ) );
    }
}
