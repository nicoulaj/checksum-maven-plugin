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
import io.github.nicoulaj.maven.plugins.checksum.digest.DigesterFactory;
import io.github.nicoulaj.maven.plugins.checksum.mojo.ChecksumFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.security.NoSuchAlgorithmException;

/**
 * An {@link ExecutionTarget} that writes digests to separate files.
 *
 * @author <a href="mailto:julien.nicoulaud@gmail.com">Julien Nicoulaud</a>
 * @since 1.0
 */
public class OneHashPerFileTarget
    implements ExecutionTarget
{
    /**
     * Encoding to use for generated files.
     */
    protected final String encoding;

    /**
     * The files output directory, null to write each file next to the original.
     */
    protected final File outputDirectory;

    /**
     * List of listeners which are notified every time a checksum file is created.
     *
     * @since 1.3
     */
    protected final Iterable<? extends ArtifactListener> artifactListeners;

    /**
     * The format of the checksum files.
     *
     * @since 2.0.0
     */
    protected final ChecksumFileFormat format;

    /**
     * Constructor.
     *
     * @param encoding          the encoding to use for generated files.
     * @param outputDirectory   the files output directory, null to write each file next to the original.
     * @param artifactListeners listeners which are notified every time a checksum file is created.
     * @param format            the format of the checksum files.
     */
    public OneHashPerFileTarget( String encoding, File outputDirectory,
                                 Iterable<? extends ArtifactListener> artifactListeners, ChecksumFileFormat format )
    {
        this.encoding = encoding;
        this.outputDirectory = outputDirectory;
        this.artifactListeners = artifactListeners;
        this.format = format;
    }

    /** {@inheritDoc} */
    @Override
    public void init()
        throws ExecutionTargetInitializationException
    {
        // Make sure the output directory exists or can be created.
        if ( outputDirectory != null )
        {
            if ( outputDirectory.exists() && !outputDirectory.isDirectory() )
            {
                throw new ExecutionTargetInitializationException(
                    "'" + outputDirectory.getPath() + "' already exists and is not a directory." );
            }
            outputDirectory.mkdirs();
        }
    }

    /** {@inheritDoc} */
    @Override
    public void write( String digest, ChecksumFile file, String algorithm )
        throws ExecutionTargetWriteException
    {
        try
        {
            File directory = ( outputDirectory != null ) ? outputDirectory : file.getFile().getParentFile();
            String fileExtension = DigesterFactory.getInstance().getFileDigester( algorithm ).getFileExtension();
            File outputFile = new File( directory, file.getFile().getName() + fileExtension );
            Files.write( outputFile.toPath(),
                         format.format( digest, algorithm, file.getFile().getName() ).getBytes( encoding ) );

            for ( ArtifactListener artifactListener : artifactListeners )
            {
                artifactListener.artifactCreated( outputFile, fileExtension, file.getExtension(), file.getClassifier() );
            }
        }
        catch ( IOException | NoSuchAlgorithmException e )
        {
            throw new ExecutionTargetWriteException( e.getMessage() );
        }
    }

    /** {@inheritDoc} */
    @Override
    public void close( String subPath )
    {
        // Nothing to do
    }
}
