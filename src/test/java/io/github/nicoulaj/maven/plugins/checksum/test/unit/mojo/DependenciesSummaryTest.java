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
package io.github.nicoulaj.maven.plugins.checksum.test.unit.mojo;

import io.github.nicoulaj.maven.plugins.checksum.execution.ExecutionException;
import io.github.nicoulaj.maven.plugins.checksum.mojo.DependenciesSummary;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link DependenciesSummary}.
 */
class DependenciesSummaryTest
{
    @TempDir
    Path directory;

    private Path summary( String content )
        throws IOException
    {
        return Files.writeString( directory.resolve( "summary.csv" ), content );
    }

    private void assertRejected( String content, String message )
        throws IOException
    {
        Path file = summary( content );
        ExecutionException e = assertThrows( ExecutionException.class, () -> DependenciesSummary.read( file.toFile() ) );
        assertTrue( e.getMessage().contains( message ), e.getMessage() );
    }

    @Test
    void readsDigests()
        throws Exception
    {
        assertEquals( Map.of( "a.jar", List.of( Map.of( "MD5", "1", "SHA-256", "2" ) ),
                              "b.jar", List.of( Map.of( "MD5", "3", "SHA-256", "4" ) ) ),
                      DependenciesSummary.read( summary( "#File,MD5,SHA-256\na.jar,1,2\nb.jar,3,4\n\n" ).toFile() ) );
    }

    @Test
    void keepsFilesWithTheSameName()
        throws Exception
    {
        assertEquals( Map.of( "a.jar", List.of( Map.of( "MD5", "1" ), Map.of( "MD5", "2" ) ) ),
                      DependenciesSummary.read( summary( "#File,MD5\na.jar,1\na.jar,2\n" ).toFile() ) );
    }

    @Test
    void rejectsMissingHeader()
        throws Exception
    {
        assertRejected( "a.jar,1\n", "must start with a header" );
        assertRejected( "#File\na.jar\n", "must start with a header" );
    }

    @Test
    void rejectsMissingDigests()
        throws Exception
    {
        assertRejected( "#File,SHA-256\na.jar,\n", "no SHA-256 digest for a.jar" );
        assertRejected( "#File,SHA-256\na.jar\n", "no SHA-256 digest for a.jar" );
        assertRejected( "#File,MD5,SHA-256\na.jar,1\n", "no SHA-256 digest for a.jar" );
    }

    @Test
    void rejectsUnreadableFile()
    {
        ExecutionException e =
            assertThrows( ExecutionException.class, () -> DependenciesSummary.read( directory.toFile() ) );
        assertTrue( e.getMessage().contains( "Could not read the summary file" ), e.getMessage() );
    }
}
