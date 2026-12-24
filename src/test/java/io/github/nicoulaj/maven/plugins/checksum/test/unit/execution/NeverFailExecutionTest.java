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

import io.github.nicoulaj.maven.plugins.checksum.execution.NeverFailExecution;
import io.github.nicoulaj.maven.plugins.checksum.execution.target.CsvSummaryFileTarget;
import io.github.nicoulaj.maven.plugins.checksum.execution.target.ExecutionTarget;
import io.github.nicoulaj.maven.plugins.checksum.execution.target.ExecutionTargetInitializationException;
import io.github.nicoulaj.maven.plugins.checksum.mojo.ChecksumFile;
import org.apache.maven.plugin.logging.SystemStreamLog;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link NeverFailExecution}.
 */
class NeverFailExecutionTest
{
    /**
     * A target that can not be initialized.
     */
    private static class BrokenTarget
        implements ExecutionTarget
    {
        @Override
        public void init()
            throws ExecutionTargetInitializationException
        {
            throw new ExecutionTargetInitializationException( "broken" );
        }

        @Override
        public void write( String digest, ChecksumFile file, String algorithm )
        {
            throw new AssertionError( "should have been removed" );
        }

        @Override
        public void close( String subPath )
        {
            throw new AssertionError( "should have been removed" );
        }
    }

    @Test
    void ignoresTargetsThatFailToInitialize( @TempDir Path directory )
        throws Exception
    {
        Path file = Files.writeString( directory.resolve( "file" ), "content" );
        Path summary = directory.resolve( "summary.csv" );

        NeverFailExecution execution = new NeverFailExecution( new SystemStreamLog() );
        execution.setAlgorithms( List.of( "SHA-256" ) );
        execution.addFile( new ChecksumFile( "", file.toFile(), null, null ) );
        execution.addTarget( new BrokenTarget() );
        execution.addTarget( new BrokenTarget() );
        execution.addTarget( new CsvSummaryFileTarget( summary.toFile(), "UTF-8", List.of() ) );
        execution.run();

        assertTrue( Files.readString( summary ).contains( "file," ) );
    }

    @Test
    void reportsErrorsAndWritesTheOtherDigests( @TempDir Path directory )
        throws Exception
    {
        Path file = Files.writeString( directory.resolve( "file" ), "content" );
        Path summary = directory.resolve( "summary.csv" );
        List<String> warnings = new ArrayList<>();

        NeverFailExecution execution = new NeverFailExecution( new SystemStreamLog()
        {
            @Override
            public void warn( CharSequence content )
            {
                warnings.add( content.toString() );
            }
        } );
        execution.setAlgorithms( List.of( "FOO", "MD5" ) );
        execution.addFile( new ChecksumFile( "", directory.resolve( "missing" ).toFile(), null, null ) );
        execution.addFile( new ChecksumFile( "", file.toFile(), null, null ) );
        execution.addTarget( new FailingTarget( true ) );
        execution.addTarget( new CsvSummaryFileTarget( summary.toFile(), "UTF-8", List.of() ) );
        execution.run();

        assertEquals( List.of( "#File,MD5", "file,9a0364b9e99bb480dd25e1f0284c8555" ), Files.readAllLines( summary ) );
        assertEquals( 5, warnings.size(), warnings::toString );
        assertEquals( "Unsupported algorithm FOO.", warnings.get( 0 ) );
        assertTrue( warnings.get( 1 ).startsWith( "Unable to calculate MD5 hash for missing: " ), warnings.get( 1 ) );
        assertEquals( List.of( "Unsupported algorithm FOO.", "write failed", "close failed" ), warnings.subList( 2, 5 ) );
    }
}
