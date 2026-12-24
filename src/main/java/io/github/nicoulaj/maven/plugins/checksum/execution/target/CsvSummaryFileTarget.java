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
 * An {@link ExecutionTarget} that writes digests to a CSV file.
 *
 * @author <a href="mailto:julien.nicoulaud@gmail.com">Julien Nicoulaud</a>
 * @since 1.0
 */
public class CsvSummaryFileTarget
    extends AbstractSummaryFileTarget
{
    /**
     * The CSV column separator character.
     */
    public static final String CSV_COLUMN_SEPARATOR = ",";

    /**
     * The CSV comment marker character.
     */
    public static final String CSV_COMMENT_MARKER = "#";

    /**
     * Constructor.
     *
     * @param summaryFile       the file to which the summary should be written.
     * @param encoding          the encoding to use for generated files.
     * @param artifactListeners listeners which are notified when the summary file is created.
     */
    public CsvSummaryFileTarget( File summaryFile, String encoding, Iterable<? extends ArtifactListener> artifactListeners )
    {
        super( summaryFile, encoding, "csv", artifactListeners );
    }

    /** {@inheritDoc} */
    @Override
    protected String format( List<ChecksumFile> files, String subPath )
    {
        StringBuilder sb = new StringBuilder();

        sb.append( CSV_COMMENT_MARKER ).append( "File" );
        for ( String algorithm : algorithms )
        {
            sb.append( CSV_COLUMN_SEPARATOR ).append( algorithm );
        }

        for ( ChecksumFile file : files )
        {
            sb.append( LINE_SEPARATOR ).append( file.getRelativePath( file, subPath ) );
            for ( String algorithm : algorithms )
            {
                sb.append( CSV_COLUMN_SEPARATOR ).append( filesHashcodes.get( file ).getOrDefault( algorithm, "" ) );
            }
        }

        return sb.append( LINE_SEPARATOR ).toString();
    }
}
