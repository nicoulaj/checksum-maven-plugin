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

import io.github.nicoulaj.maven.plugins.checksum.mojo.ArtifactsMojo;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.net.URL;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Checks the user properties of the parameters, in the generated plugin descriptor.
 */
public class UserPropertiesTest
{
    /**
     * Parameters that can not be set with a property named <code>checksum.*</code>. The names of summary files have none
     * because all goals would write to the same file.
     */
    private static final Set<String> EXCEPTIONS =
        Set.of( "appendFilename", "csvSummaryFile", "encoding", "file", "fileSets", "project", "shasumSummaryFile",
                "xmlSummaryFile" );

    @Test
    public void parametersHaveUserProperties()
        throws Exception
    {
        Set<String> withoutProperty = new TreeSet<>();
        NodeList mojos = readDescriptor().getElementsByTagName( "mojo" );
        for ( int i = 0; i < mojos.getLength(); i++ )
        {
            Element mojo = (Element) mojos.item( i );
            if ( "help".equals( text( mojo, "goal" ) ) )
            {
                continue;
            }
            Element configuration = (Element) mojo.getElementsByTagName( "configuration" ).item( 0 );
            NodeList parameters = mojo.getElementsByTagName( "parameter" );
            for ( int j = 0; j < parameters.getLength(); j++ )
            {
                String name = text( (Element) parameters.item( j ), "name" );
                NodeList values = configuration.getElementsByTagName( name );
                if ( values.getLength() == 0 || !values.item( 0 ).getTextContent().startsWith( "${checksum." ) )
                {
                    withoutProperty.add( name );
                }
            }
        }
        assertEquals( new TreeSet<>( EXCEPTIONS ), withoutProperty );
    }

    private static Document readDescriptor()
        throws Exception
    {
        URL classes = ArtifactsMojo.class.getProtectionDomain().getCodeSource().getLocation();
        try ( InputStream input = new URL( classes, "META-INF/maven/plugin.xml" ).openStream() )
        {
            return DocumentBuilderFactory.newInstance().newDocumentBuilder().parse( input );
        }
    }

    private static String text( Element parent, String tag )
    {
        return parent.getElementsByTagName( tag ).item( 0 ).getTextContent();
    }
}
