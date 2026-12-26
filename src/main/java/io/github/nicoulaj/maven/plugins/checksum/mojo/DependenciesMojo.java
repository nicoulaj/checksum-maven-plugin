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
package io.github.nicoulaj.maven.plugins.checksum.mojo;

import org.apache.maven.artifact.Artifact;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.project.MavenProjectHelper;
import org.apache.maven.plugins.annotations.ResolutionScope;

import javax.inject.Inject;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

/**
 * Compute project dependencies checksum digests and store them in a summary file.
 *
 * @author <a href="mailto:julien.nicoulaud@gmail.com">Julien Nicoulaud</a>
 * @since 1.0
 */
@Mojo(
    name = DependenciesMojo.NAME,
    defaultPhase = LifecyclePhase.VERIFY,
    requiresProject = true,
    inheritByDefault = false,
    requiresDependencyResolution = ResolutionScope.TEST,
    threadSafe = true )
public class DependenciesMojo
    extends AbstractChecksumMojo
{
    /**
     * The mojo name.
     */
    public static final String NAME = "dependencies";

    /**
     * Indicates whether the build will store checksums in separate files (one file per algorithm per artifact).
     *
     * @since 1.0
     */
    @Parameter( property = "checksum.individualFiles", defaultValue = "false" )
    protected boolean individualFiles;

    /**
     * The directory where output files will be stored. Leave unset to have each file next to the source file.
     *
     * @since 1.0
     */
    @Parameter( property = "checksum.individualFilesOutputDirectory", defaultValue = "${project.build.directory}" )
    protected String individualFilesOutputDirectory;

    /**
     * Indicates whether the build will store checksums to a single CSV summary file.
     *
     * @since 1.0
     */
    @Parameter( property = "checksum.csvSummary", defaultValue = "true" )
    protected boolean csvSummary;

    /**
     * The name of the summary file created if the option is activated.
     *
     * @see #csvSummary
     * @since 1.0
     */
    @Parameter( defaultValue = "dependencies-checksums.csv" )
    protected String csvSummaryFile;

    /**
     * Indicates whether the build will store checksums to a single XML summary file.
     *
     * @since 1.0
     */
    @Parameter( property = "checksum.xmlSummary", defaultValue = "false" )
    protected boolean xmlSummary;

    /**
     * The name of the summary file created if the option is activated.
     *
     * @see #xmlSummary
     * @since 1.0
     */
    @Parameter( defaultValue = "dependencies-checksums.xml" )
    protected String xmlSummaryFile;

    /**
     * Indicates whether the build will store checksums to a single shasum summary file.
     *
     * @since 1.3
     */
    @Parameter( property = "checksum.shasumSummary", defaultValue = "false" )
    protected boolean shasumSummary;

    /**
     * The name of the summary file created if the option is activated.
     *
     * @see #shasumSummary
     * @since 1.3
     */
    @Parameter( defaultValue = "dependencies-checksums.sha" )
    protected String shasumSummaryFile;

    /**
     * The dependency scopes to include.
     *
     * <p>Allowed values are compile, test, runtime, provided and system.<br>All scopes are included by default.
     *
     * <p> Use the following syntax:
     * <pre>&lt;scopes&gt;
     *   &lt;scope&gt;compile&lt;scope&gt;
     *   &lt;scope&gt;runtime&lt;scope&gt;
     * &lt;/scopes&gt;</pre>
     *
     * @since 1.0
     */
    @Parameter( property = "checksum.scopes" )
    protected List<String> scopes;

    /**
     * The dependency types to include.
     *
     * <p>All types are included by default.
     *
     * <p> Use the following syntax:
     * <pre>&lt;types&gt;
     *   &lt;type&gt;jar&lt;type&gt;
     *   &lt;type&gt;zip&lt;type&gt;
     * &lt;/types&gt;</pre>
     *
     * @since 1.0
     */
    @Parameter( property = "checksum.types" )
    protected List<String> types;

    /**
     * Whether to include transitive dependencies, or only direct dependencies. Defaults to true since 2.0.0.
     *
     * @since 1.0
     */
    @Parameter( property = "checksum.transitive", defaultValue = "true" )
    protected boolean transitive;

    /**
     * Comma-separated list of groupIds to include, as prefixes. All groupIds are included by default.
     *
     * @since 2.0.0
     */
    @Parameter( property = "checksum.includeGroupIds" )
    protected String includeGroupIds;

    /**
     * Comma-separated list of groupIds to exclude, as prefixes. Takes precedence over {@link #includeGroupIds}.
     *
     * @since 2.0.0
     */
    @Parameter( property = "checksum.excludeGroupIds" )
    protected String excludeGroupIds;

    /**
     * Comma-separated list of artifactIds to include. All artifactIds are included by default.
     *
     * @since 2.0.0
     */
    @Parameter( property = "checksum.includeArtifactIds" )
    protected String includeArtifactIds;

    /**
     * Comma-separated list of artifactIds to exclude. Takes precedence over {@link #includeArtifactIds}.
     *
     * @since 2.0.0
     */
    @Parameter( property = "checksum.excludeArtifactIds" )
    protected String excludeArtifactIds;

    /**
     * Constructor.
     *
     * @param projectHelper the Maven project helper
     */
    @Inject
    public DependenciesMojo( MavenProjectHelper projectHelper )
    {
        super(projectHelper, false, true, true);
    }

    /**
     * {@inheritDoc}
     *
     * Build the list of files from which digests should be generated.
     *
     * <p>The list is composed of the project dependencies.</p>
     */
    @Override
    protected List<ChecksumFile> getFilesToProcess()
    {
        List<ChecksumFile> files = new LinkedList<>();

        Set<Artifact> artifacts = transitive ?  project.getArtifacts() : project.getDependencyArtifacts();
        artifacts = DependencyFilters.filter( artifacts, includeGroupIds, excludeGroupIds, includeArtifactIds, excludeArtifactIds );
        for ( Artifact artifact : artifacts )
        {
            if ( DependencyFilters.isIncluded( artifact, scopes, types ) && artifact.getFile() != null )
            {
                files.add( new ChecksumFile( "", artifact.getFile(), artifact.getType(), artifact.getClassifier() ) );
            }
        }

        return files;
    }

    /** {@inheritDoc} */
    @Override
    protected boolean isIndividualFiles()
    {
        return individualFiles;
    }

    /** {@inheritDoc} */
    @Override
    protected String getIndividualFilesOutputDirectory()
    {
        return individualFilesOutputDirectory;
    }

    /** {@inheritDoc} */
    @Override
    protected boolean isCsvSummary()
    {
        return csvSummary;
    }

    /** {@inheritDoc} */
    @Override
    protected String getCsvSummaryFile()
    {
        return csvSummaryFile;
    }

    /** {@inheritDoc} */
    @Override
    protected boolean isXmlSummary()
    {
        return xmlSummary;
    }

    /** {@inheritDoc} */
    @Override
    protected String getXmlSummaryFile()
    {
        return xmlSummaryFile;
    }

    /** {@inheritDoc} */
    @Override
    protected boolean isShasumSummary()
    {
        return shasumSummary;
    }

    /** {@inheritDoc} */
    @Override
    protected String getShasumSummaryFile()
    {
        return shasumSummaryFile;
    }
}
