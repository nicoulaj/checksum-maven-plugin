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
package io.github.nicoulaj.maven.plugins.checksum.execution.target;

import io.github.nicoulaj.maven.plugins.checksum.artifacts.ArtifactListener;
import io.github.nicoulaj.maven.plugins.checksum.mojo.ChecksumFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SortedSet;
import java.util.TreeSet;

/**
 * Base class for {@link ExecutionTarget} implementations that collect all digests and write them to a single file on close.
 *
 * @since 2.0.0
 */
public abstract class AbstractSummaryFileTarget
    implements ExecutionTarget
{
    /**
     * The line separator.
     */
    public static final String LINE_SEPARATOR = System.lineSeparator();

    /**
     * Encoding to use for generated files.
     */
    protected final String encoding;

    /**
     * The association file =&gt; (algorithm,hashcode).
     */
    protected Map<ChecksumFile, Map<String, String>> filesHashcodes;

    /**
     * The set of algorithms encountered.
     */
    protected SortedSet<String> algorithms;

    /**
     * The target file where the summary is written.
     */
    protected final File summaryFile;

    /**
     * The type under which the summary file is attached to the project.
     */
    private final String attachedType;

    /**
     * List of listeners which are notified when the summary file is created.
     */
    protected final Iterable<? extends ArtifactListener> artifactListeners;

    /**
     * Constructor.
     *
     * @param summaryFile       the file to which the summary should be written.
     * @param encoding          the encoding to use for generated files.
     * @param attachedType      the type under which the summary file is attached to the project.
     * @param artifactListeners listeners which are notified when the summary file is created.
     */
    protected AbstractSummaryFileTarget( File summaryFile, String encoding, String attachedType,
                                         Iterable<? extends ArtifactListener> artifactListeners )
    {
        this.summaryFile = summaryFile;
        this.encoding = encoding;
        this.attachedType = attachedType;
        this.artifactListeners = artifactListeners;
    }

    /** {@inheritDoc} */
    @Override
    public void init()
    {
        filesHashcodes = new HashMap<>();
        algorithms = new TreeSet<>();
    }

    /** {@inheritDoc} */
    @Override
    public void write( String digest, ChecksumFile file, String algorithm )
    {
        filesHashcodes.computeIfAbsent( file, f -> new HashMap<>() ).put( algorithm, digest );
        algorithms.add( algorithm );
    }

    /** {@inheritDoc} */
    @Override
    public void close( String subPath )
        throws ExecutionTargetCloseException
    {
        // Sort files by path, like shell globbing does.
        List<ChecksumFile> files = filesHashcodes.keySet().stream()
            .sorted( Comparator.comparing( file -> file.getRelativePath( file, subPath ) ) )
            .toList();

        String content = format( files, subPath );

        try
        {
            Files.createDirectories( summaryFile.getAbsoluteFile().getParentFile().toPath() );
        }
        catch ( IOException e )
        {
            throw new ExecutionTargetCloseException( "Could not create summary file parent directory", e );
        }

        try
        {
            Files.write( summaryFile.toPath(), content.getBytes( encoding ), StandardOpenOption.CREATE );
        }
        catch ( IOException e )
        {
            throw new ExecutionTargetCloseException( "Failed writing to output summary file", e );
        }

        for ( ArtifactListener artifactListener : artifactListeners )
        {
            artifactListener.artifactCreated( summaryFile, attachedType, null, null );
        }
    }

    /**
     * Format the content of the summary file.
     *
     * @param files   the processed files, in the order in which they should be written.
     * @param subPath the root of the relative path, null to output file names only.
     * @return the content of the summary file.
     * @throws ExecutionTargetCloseException if the summary can not be generated.
     */
    protected abstract String format( List<ChecksumFile> files, String subPath )
        throws ExecutionTargetCloseException;
}
