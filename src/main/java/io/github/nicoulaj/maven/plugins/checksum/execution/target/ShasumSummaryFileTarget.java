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
import java.util.List;

/**
 * An {@link ExecutionTarget} that writes digests to a {@code shasum} file compatible with
 * "{@code shasum -b -a <algo> <files> > sha.sum}". For compatibility with {@code shasum} only SHA-1, SHA-224, SHA-256,
 * SHA-384, SHA-512, SHA-512224 and SHA-512256 are supported. Only one algorithm may be used at a time.
 *
 * @author <a href="mailto:julien.nicoulaud@gmail.com">Julien Nicoulaud</a>
 * @author Mike Duigou
 * @since 1.3
 */
public class ShasumSummaryFileTarget
    extends AbstractSummaryFileTarget
{
    /**
     * The shasum field separator, including the marker for binary mode.
     */
    public static final String SHASUM_FIELD_SEPARATOR = " *";

    /**
     * Constructor.
     *
     * @param summaryFile       the file to which the summary should be written.
     * @param encoding          the encoding to use for generated files.
     * @param artifactListeners listeners which are notified when the summary file is created.
     */
    public ShasumSummaryFileTarget( File summaryFile, String encoding, Iterable<? extends ArtifactListener> artifactListeners )
    {
        super( summaryFile, encoding, "sum", artifactListeners );
    }

    /** {@inheritDoc} */
    @Override
    protected String format( List<ChecksumFile> files, String subPath )
        throws ExecutionTargetCloseException
    {
        // The format has no room for the algorithm name.
        if ( algorithms.size() > 1 )
        {
            throw new ExecutionTargetCloseException(
                "The shasum summary file supports only one algorithm, but several are configured: "
                    + String.join( ", ", algorithms )
                    + ". Use one plugin execution per algorithm, each with its own shasumSummaryFile." );
        }

        StringBuilder sb = new StringBuilder();
        for ( ChecksumFile file : files )
        {
            sb.append( filesHashcodes.get( file ).get( algorithms.first() ) )
                .append( SHASUM_FIELD_SEPARATOR )
                .append( file.getRelativePath( file, subPath ) )
                .append( LINE_SEPARATOR );
        }
        return sb.toString();
    }
}
