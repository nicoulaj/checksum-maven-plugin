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

import io.github.nicoulaj.maven.plugins.checksum.execution.ExecutionException;
import io.github.nicoulaj.maven.plugins.checksum.execution.target.ChecksumFileFormat;
import org.apache.maven.artifact.Artifact;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.project.MavenProjectHelper;
import org.apache.maven.shared.artifact.filter.collection.ClassifierFilter;

import javax.inject.Inject;
import java.io.File;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

/**
 * Compute project artifact's checksum digests and store them in individual files and/or a summary file.
 * Optionally attaches the checksum files as additional project artifacts.
 *
 * @author <a href="mailto:julien.nicoulaud@gmail.com">Julien Nicoulaud</a>
 * @since 1.0
 */
@Mojo(
    name = ArtifactsMojo.NAME,
    defaultPhase = LifecyclePhase.VERIFY,
    requiresProject = true,
    inheritByDefault = false,
    threadSafe = true )
public class ArtifactsMojo
    extends AbstractChecksumMojo
{

    /**
     * The mojo name.
     */
    public static final String NAME = "artifacts";

    /**
     * Indicates whether the build will store checksums in separate files (one file per algorithm per artifact).
     *
     * @since 1.0
     */
    @Parameter( property = "checksum.individualFiles", defaultValue = "true" )
    protected boolean individualFiles;

    /**
     * The directory where output files will be stored. Leave unset to have each file next to the source file.
     *
     * @since 1.0
     */
    @Parameter( property = "checksum.individualFilesOutputDirectory" )
    protected String individualFilesOutputDirectory;

    /**
     * Indicates whether the build will store checksums to a single CSV summary file.
     *
     * @since 1.0
     */
    @Parameter( property = "checksum.csvSummary", defaultValue = "false" )
    protected boolean csvSummary;

    /**
     * The name of the summary file created if the option is activated.
     *
     * @see #csvSummary
     * @since 1.0
     */
    @Parameter( defaultValue = "artifacts-checksums.csv" )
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
    @Parameter( defaultValue = "artifacts-checksums.xml" )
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
    @Parameter( defaultValue = "artifacts-checksums.sha" )
    protected String shasumSummaryFile;

    /**
     * Append the artifact filename in the generated checksum file.
     * This parameter require the parameter individualFiles be equal to true.
     *
     * @see #individualFiles
     * @since 1.4
     * @deprecated Use {@link #outputFormat} with value <code>gnu</code>.
     */
    @Deprecated
    @Parameter( defaultValue = "false" )
    protected boolean appendFilename;

    /**
     * The format of the individual checksum files. Requires {@link #individualFiles} to be true.
     *
     * <ul>
     * <li><code>plain</code>: only the digest.</li>
     * <li><code>gnu</code>: the digest and the file name, can be verified with <code>sha256sum -c</code> and similar tools.</li>
     * <li><code>bsd</code>: the algorithm, the file name and the digest, like <code>sha256sum --tag</code>.</li>
     * </ul>
     *
     * @since 2.0.0
     */
    @Parameter( property = "checksum.outputFormat", defaultValue = "plain" )
    protected String outputFormat;

    /**
     * Whether checksum files in <code>gnu</code> or <code>bsd</code> format refer to artifacts by the name they have in
     * Maven repositories (<code>artifactId-version-classifier.extension</code>) rather than by their name in the build
     * directory. Defaults to the value of {@link #attachChecksums}, because attached checksums end up in a repository.
     *
     * @since 2.0.0
     */
    @Parameter( property = "checksum.useRepositoryFileNames" )
    protected Boolean useRepositoryFileNames;

    /**
     * Whether to skip checksum generation for the project's main artifact.
     */
    @Parameter( property = "checksum.excludeMainArtifact", defaultValue = "false" )
    protected boolean excludeMainArtifact;

    /**
     * Comma-separated list of classifiers. For all secondary project artifacts having any of the given classifiers checksums are generated.
     * If not set all secondary project artifacts are considered.
     */
    @Parameter( property = "checksum.includeClassifiers" )
    protected String includeClassifiers;

    /**
     * Comma-separated list of classifiers. For all secondary project artifacts having any of the given classifiers checksums are not generated.
     * Takes precedence over {@link #includeClassifiers}.
     */
    @Parameter( property = "checksum.excludeClassifiers" )
    protected String excludeClassifiers;

    /**
     * Comma-separated list of extensions. If set, checksums are generated only for the secondary project artifacts having
     * any of the given extensions. <code>asc</code> matches both <code>asc</code> and <code>jar.asc</code>.
     *
     * @since 2.0.0
     */
    @Parameter( property = "checksum.includeExtensions" )
    protected String includeExtensions;

    /**
     * Comma-separated list of extensions. Checksums are not generated for the secondary project artifacts having any of the
     * given extensions. Takes precedence over {@link #includeExtensions}.
     *
     * @since 2.0.0
     */
    @Parameter( property = "checksum.excludeExtensions" )
    protected String excludeExtensions;

    /**
     * Constructor.
     *
     * @param projectHelper the Maven project helper
     */
    @Inject
    public ArtifactsMojo( MavenProjectHelper projectHelper )
    {
        super(projectHelper, false, true, true);
    }

    /**
     * {@inheritDoc}
     *
     * Build the list of files from which digests should be generated.
     *
     * <p>The list is composed of the project main and attached artifacts.</p>
     * @see #hasValidFile(org.apache.maven.artifact.Artifact)
     */
    @Override
    protected List<ChecksumFile> getFilesToProcess()
    {
        List<ChecksumFile> files = new LinkedList<>();

        // Add project main artifact.
        if ( !excludeMainArtifact && hasValidFile( project.getArtifact() ) )
        {
            files.add( toChecksumFile( project.getArtifact(), null ) );
        }

        // Add projects attached.
        if ( project.getAttachedArtifacts() != null )
        {
            Set<Artifact> filteredArtifacts = new HashSet<>(project.getAttachedArtifacts());
            ClassifierFilter classifierFilter = new ClassifierFilter( includeClassifiers, excludeClassifiers );
            filteredArtifacts = classifierFilter.filter( filteredArtifacts );
            for ( Artifact artifact : filteredArtifacts )
            {
                if ( hasValidFile( artifact ) && hasIncludedExtension( artifact ) )
                {
                    files.add( toChecksumFile( artifact, artifact.getClassifier() ) );
                }
            }
        }
        return files;
    }

    private ChecksumFile toChecksumFile( Artifact artifact, String classifier )
    {
        String extension = artifact.getArtifactHandler().getExtension();
        String publishedName = null;
        if ( useRepositoryFileNames != null ? useRepositoryFileNames : attachChecksums )
        {
            publishedName = artifact.getArtifactId() + "-" + artifact.getBaseVersion()
                + ( classifier == null || classifier.isEmpty() ? "" : "-" + classifier ) + "." + extension;
        }
        return new ChecksumFile( "", artifact.getFile(), extension, classifier, publishedName );
    }

    private boolean hasIncludedExtension( Artifact artifact )
    {
        String extension = artifact.getArtifactHandler().getExtension();
        return ( isBlank( includeExtensions ) || matches( extension, includeExtensions ) )
            && ( isBlank( excludeExtensions ) || !matches( extension, excludeExtensions ) );
    }

    private static boolean isBlank( String value )
    {
        return value == null || value.isBlank();
    }

    private static boolean matches( String extension, String patterns )
    {
        return Arrays.stream( patterns.split( "," ) )
            .map( String::trim )
            .filter( pattern -> !pattern.isEmpty() )
            .anyMatch( pattern -> extension.equals( pattern ) || extension.endsWith( "." + pattern ) );
    }

    /**
     * Decide whether the artifact file should be processed.
     *
     * <p>Excludes the project POM file and any file outside the build directory, because this could lead to writing
     * files on the user local repository for example.</p>
     *
     * @param artifact the artifact to check.
     * @return true if the artifact should be included in the files to process.
     */
    protected boolean hasValidFile( Artifact artifact )
    {
        // Make sure the file exists.
        boolean hasValidFile = artifact != null && artifact.getFile() != null && artifact.getFile().exists();

        // Exclude project POM file.
        hasValidFile = hasValidFile && !artifact.getFile().getPath().equals( project.getFile().getPath() );

        // Exclude files outside of build directory.
        hasValidFile = hasValidFile && artifact.getFile().toPath().toAbsolutePath().normalize().startsWith(
            new File( project.getBuild().getDirectory() ).toPath().toAbsolutePath().normalize() );

        return hasValidFile;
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
    protected ChecksumFileFormat getChecksumFileFormat()
        throws ExecutionException
    {
        ChecksumFileFormat format = parseFormat( outputFormat );
        return appendFilename && format == ChecksumFileFormat.PLAIN ? ChecksumFileFormat.GNU : format;
    }

    /** {@inheritDoc} */
    @Override
    protected boolean isCsvSummary()
    {
        return csvSummary;
    }

    /**
     * {@inheritDoc}
     *
     * @return a {@link java.lang.String} object
     */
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
