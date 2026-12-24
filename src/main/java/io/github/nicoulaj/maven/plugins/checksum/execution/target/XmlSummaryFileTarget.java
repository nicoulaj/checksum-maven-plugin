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
import org.codehaus.plexus.util.xml.PrettyPrintXMLWriter;

import java.io.File;
import java.io.StringWriter;
import java.util.List;
import java.util.Map;

/**
 * An {@link ExecutionTarget} that writes digests to an XML file.
 *
 * @author <a href="mailto:julien.nicoulaud@gmail.com">Julien Nicoulaud</a>
 * @since 1.0
 */
public class XmlSummaryFileTarget
    extends AbstractSummaryFileTarget
{
    /**
     * The number of spaces used to indent the output file.
     */
    public static final int XML_INDENTATION_SIZE = 2;

    /**
     * Constructor.
     *
     * @param summaryFile       the file to which the summary should be written.
     * @param encoding          the encoding to use for generated files.
     * @param artifactListeners listeners which are notified when the summary file is created.
     */
    public XmlSummaryFileTarget( File summaryFile, String encoding, Iterable<? extends ArtifactListener> artifactListeners )
    {
        super( summaryFile, encoding, "xml", artifactListeners );
    }

    /** {@inheritDoc} */
    @Override
    protected String format( List<ChecksumFile> files, String subPath )
    {
        StringWriter output = new StringWriter();
        PrettyPrintXMLWriter xmlWriter = new PrettyPrintXMLWriter( output, " ".repeat( XML_INDENTATION_SIZE ) );
        xmlWriter.startElement( "files" );
        for ( ChecksumFile file : files )
        {
            xmlWriter.startElement( "file" );
            xmlWriter.addAttribute( "name", file.getRelativePath( file, subPath ) );
            for ( Map.Entry<String, String> hashcode : filesHashcodes.get( file ).entrySet() )
            {
                xmlWriter.startElement( "hashcode" );
                xmlWriter.addAttribute( "algorithm", hashcode.getKey() );
                xmlWriter.writeText( hashcode.getValue() );
                xmlWriter.endElement();
            }
            xmlWriter.endElement();
        }
        xmlWriter.endElement();
        return output.toString();
    }
}
