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
package io.github.nicoulaj.maven.plugins.checksum.test.unit.execution;

import io.github.nicoulaj.maven.plugins.checksum.execution.ExecutionException;
import io.github.nicoulaj.maven.plugins.checksum.execution.FailOnErrorExecution;
import io.github.nicoulaj.maven.plugins.checksum.execution.target.ExecutionTarget;
import io.github.nicoulaj.maven.plugins.checksum.execution.target.OneHashPerFileTarget;
import io.github.nicoulaj.maven.plugins.checksum.execution.target.ChecksumFileFormat;
import io.github.nicoulaj.maven.plugins.checksum.mojo.ChecksumFile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link FailOnErrorExecution}.
 */
class FailOnErrorExecutionTest
{
    @TempDir
    Path directory;

    private Path file;

    @BeforeEach
    void createFile()
        throws IOException
    {
        file = Files.writeString( directory.resolve( "file" ), "content" );
    }

    private static void assertFails( String message, Path file, String algorithm, ExecutionTarget target )
    {
        FailOnErrorExecution execution = new FailOnErrorExecution();
        execution.setAlgorithms( List.of( algorithm ) );
        execution.addFile( new ChecksumFile( "", file.toFile(), null, null ) );
        execution.addTarget( target );
        ExecutionException e = assertThrows( ExecutionException.class, execution::run );
        assertTrue( e.getMessage().contains( message ), e.getMessage() );
    }

    @Test
    void failsWhenTargetCanNotBeInitialized()
    {
        assertFails( "already exists and is not a directory", file, "SHA-256",
                     new OneHashPerFileTarget( "UTF-8", file.toFile(), List.of(), ChecksumFileFormat.PLAIN ) );
    }

    @Test
    void failsWhenTargetCanNotBeWritten()
    {
        assertFails( "write failed", file, "SHA-256", new FailingTarget( true ) );
    }

    @Test
    void failsWhenTargetCanNotBeClosed()
    {
        assertFails( "close failed", file, "SHA-256", new FailingTarget( false ) );
    }

    @Test
    void failsOnUnsupportedAlgorithm()
    {
        assertFails( "Unsupported algorithm FOO.", file, "FOO", new FailingTarget( false ) );
    }

    @Test
    void failsOnMissingFile()
    {
        assertFails( "Unable to calculate SHA-256 hash for missing", directory.resolve( "missing" ), "SHA-256",
                     new FailingTarget( false ) );
    }
}
