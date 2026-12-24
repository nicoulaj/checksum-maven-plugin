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

import io.github.nicoulaj.maven.plugins.checksum.execution.target.AbstractSummaryFileTarget;
import io.github.nicoulaj.maven.plugins.checksum.execution.target.CsvSummaryFileTarget;
import io.github.nicoulaj.maven.plugins.checksum.execution.target.ExecutionTargetCloseException;
import io.github.nicoulaj.maven.plugins.checksum.execution.target.ShasumSummaryFileTarget;
import io.github.nicoulaj.maven.plugins.checksum.execution.target.XmlSummaryFileTarget;
import io.github.nicoulaj.maven.plugins.checksum.mojo.ChecksumFile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for the {@link AbstractSummaryFileTarget} implementations.
 */
class SummaryFileTargetsTest
{
    @TempDir
    Path directory;

    private File summary;

    @BeforeEach
    void createLongerExistingFile()
        throws IOException
    {
        // The previous content must not leak in the new one.
        summary = Files.writeString( directory.resolve( "summary" ), "previous content ".repeat( 100 ) ).toFile();
    }

    private String write( AbstractSummaryFileTarget target, String... algorithms )
        throws Exception
    {
        target.init();
        for ( String name : new String[]{ "b.txt", "a.txt" } )
        {
            ChecksumFile file = new ChecksumFile( "", new File( name ), null, null );
            for ( String algorithm : algorithms )
            {
                target.write( name.charAt( 0 ) + algorithm, file, algorithm );
            }
        }
        target.close( null );
        return read();
    }

    private String read()
        throws IOException
    {
        return Files.readString( summary.toPath() ).replace( "\r\n", "\n" );
    }

    @Test
    void csv()
        throws Exception
    {
        assertEquals( "#File,MD5,SM3\na.txt,aMD5,aSM3\nb.txt,bMD5,bSM3\n",
                      write( new CsvSummaryFileTarget( summary, "UTF-8", List.of() ), "SM3", "MD5" ) );
    }

    @Test
    void shasum()
        throws Exception
    {
        assertEquals( "aMD5 *a.txt\nbMD5 *b.txt\n",
                      write( new ShasumSummaryFileTarget( summary, "UTF-8", List.of() ), "MD5" ) );
    }

    @Test
    void shasumWithoutFiles()
        throws Exception
    {
        ShasumSummaryFileTarget target = new ShasumSummaryFileTarget( summary, "UTF-8", List.of() );
        target.init();
        target.close( null );
        assertEquals( "", read() );
    }

    @Test
    void shasumRejectsSeveralAlgorithms()
    {
        ExecutionTargetCloseException e = assertThrows( ExecutionTargetCloseException.class, () -> write(
            new ShasumSummaryFileTarget( summary, "UTF-8", List.of() ), "SM3", "MD5" ) );
        assertTrue( e.getMessage().contains( "MD5, SM3" ), e.getMessage() );
    }

    @Test
    void xml()
        throws Exception
    {
        assertEquals( """
                          <files>
                            <file name="a.txt">
                              <hashcode algorithm="MD5">aMD5</hashcode>
                            </file>
                            <file name="b.txt">
                              <hashcode algorithm="MD5">bMD5</hashcode>
                            </file>
                          </files>""", write( new XmlSummaryFileTarget( summary, "UTF-8", List.of() ), "MD5" ) );
    }

    @Test
    void failsWhenTheFileCanNotBeWritten()
    {
        assertCloseFails( directory.toFile(), "Failed writing to output summary file" );
        assertCloseFails( new File( summary, "child/summary" ), "Could not create summary file parent directory" );
    }

    private static void assertCloseFails( File file, String message )
    {
        CsvSummaryFileTarget target = new CsvSummaryFileTarget( file, "UTF-8", List.of() );
        target.init();
        ExecutionTargetCloseException e =
            assertThrows( ExecutionTargetCloseException.class, () -> target.close( null ) );
        assertEquals( message, e.getMessage() );
    }
}
