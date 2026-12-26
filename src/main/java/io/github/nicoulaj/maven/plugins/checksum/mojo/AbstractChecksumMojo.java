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

import io.github.nicoulaj.maven.plugins.checksum.Constants;
import io.github.nicoulaj.maven.plugins.checksum.artifacts.ArtifactAttacher;
import io.github.nicoulaj.maven.plugins.checksum.artifacts.ArtifactListener;
import io.github.nicoulaj.maven.plugins.checksum.execution.Execution;
import io.github.nicoulaj.maven.plugins.checksum.execution.ExecutionException;
import io.github.nicoulaj.maven.plugins.checksum.execution.FailOnErrorExecution;
import io.github.nicoulaj.maven.plugins.checksum.execution.NeverFailExecution;
import io.github.nicoulaj.maven.plugins.checksum.execution.target.*;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.project.MavenProject;
import org.apache.maven.project.MavenProjectHelper;
import org.codehaus.plexus.util.FileUtils;

import java.io.File;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Base class for {@code checksum-maven-plugin} mojos.
 *
 * @author <a href="mailto:julien.nicoulaud@gmail.com">Julien Nicoulaud</a>
 * @since 1.1
 */
abstract class AbstractChecksumMojo
    extends AbstractMojo
{

    /**
     * Fail if no files no process.
     */
    private final boolean defaultFailIfNoFiles;

    /**
     * Fail if no files no process.
     */
    private final boolean failIfNoAlgorithms;

    /**
     * Fail if no files no process.
     */
    private final boolean failIfNoTargets;

    /**
     * The Maven project.
     *
     * @since 1.0
     */
    @Parameter( defaultValue = "${project}", required = true, readonly = true )
    protected MavenProject project;

    /**
     * The Maven Project Helper.
     *
     * Used to attach checksums as build artifacts.
     *
     * @since 1.3
     */
    protected final MavenProjectHelper projectHelper;

    /**
     * The list of checksum algorithms used.
     *
     * <p>
     * Default value is SHA-256 (MD5 and SHA-1 before 2.0.0).
     *
     * <p>
     * Allowed values are Cksum, CRC32, ASCON-HASH256, BLAKE2B-160, BLAKE2B-256, BLAKE2B-384, BLAKE2B-512, BLAKE2S-128,
     * BLAKE2S-160, BLAKE2S-224, BLAKE2S-256, BLAKE3-256, DSTU7564-256, DSTU7564-384, DSTU7564-512, GOST3411,
     * GOST3411-2012-256, GOST3411-2012-512, KECCAK-224, KECCAK-256, KECCAK-288, KECCAK-384, KECCAK-512, MD2, MD4, MD5,
     * RIPEMD128, RIPEMD160, RIPEMD256, RIPEMD320, SHA, SHA-1, SHA-224, SHA-256, SHA3-224, SHA3-256, SHA3-384, SHA3-512,
     * SHA-384, SHA-512, SHA-512/224, SHA-512/256, SHAKE128-256, SHAKE256-512, SKEIN-1024-1024, SKEIN-1024-384,
     * SKEIN-1024-512, SKEIN-256-128, SKEIN-256-160, SKEIN-256-224, SKEIN-256-256, SKEIN-512-128, SKEIN-512-160,
     * SKEIN-512-224, SKEIN-512-256, SKEIN-512-384, SKEIN-512-512, SM3, TIGER and WHIRLPOOL.
     *
     * <p>
     * Use the following syntax:
     * <pre>&lt;algorithms&gt;
     *   &lt;algorithm&gt;SHA-256&lt;/algorithm&gt;
     *   &lt;algorithm&gt;SHA-512&lt;/algorithm&gt;
     * &lt;/algorithms&gt;</pre>
     *
     * @since 1.0
     */
    @Parameter( property = "checksum.algorithms", defaultValue = "SHA-256" )
    protected List<String> algorithms;

    /**
     * Indicates whether the build will fail if there are errors.
     *
     * @since 1.0
     */
    @Parameter( property = "checksum.failOnError", defaultValue = "true" )
    protected boolean failOnError;

    /**
     * Encoding to use for generated files.
     *
     * @since 1.0
     */
    @Parameter( property = "encoding", defaultValue = "${project.build.sourceEncoding}" )
    protected String encoding = Constants.DEFAULT_ENCODING;

    /**
     * Should the checksums be attached as build artifacts. Defaults to false.
     *
     * <p>The former user property <code>attachChecksums</code> is still supported.
     *
     * @since 1.3
     */
    @Parameter( property = "checksum.attachChecksums", defaultValue = "${attachChecksums}" )
    protected boolean attachChecksums;

    /**
     * Indicates whether the build will print checksums in the build log.
     *
     * @since 1.0
     */
    @Parameter( property = "checksum.quiet", defaultValue = "false" )
    protected boolean quiet;

    /**
     * Indicates whether the build will output relative path information as well.
     *
     * @since 1.3
     */
    @Parameter( property = "checksum.includeRelativePath", defaultValue = "false" )
    protected boolean includeRelativePath;

    /**
     * Sub path to use as the root of the relative path when including relative path in xml/csv files
     *
     * @since 1.3
     */
    @Parameter( property = "checksum.relativeSubPath", defaultValue = "" )
    protected String relativeSubPath = "";

    /**
     * Skip the execution.
     *
     * @since 2.0.0
     */
    @Parameter( property = "checksum.skip", defaultValue = "false" )
    protected boolean skip;

    /**
     * Constructor.
     *
     * @param projectHelper the Maven project helper
     * @param failIfNoFiles fail if no files to process
     * @param failIfNoAlgorithms fail if no algorithms to process
     * @param failIfNoTargets fail if no targets to process
     */
    AbstractChecksumMojo(MavenProjectHelper projectHelper, boolean failIfNoFiles, boolean failIfNoAlgorithms, boolean failIfNoTargets) {
        this.projectHelper = projectHelper;
        this.defaultFailIfNoFiles = failIfNoFiles;
        this.failIfNoAlgorithms = failIfNoAlgorithms;
        this.failIfNoTargets = failIfNoTargets;
    }

    /** {@inheritDoc} */
    @Override
    public void execute()
        throws MojoFailureException
    {
        if ( skip )
        {
            getLog().info( "Skipping execution because property checksum.skip is set." );
            return;
        }

        try
        {
            run();
        }
        catch ( ExecutionException e )
        {
            getLog().error( e.getMessage() );
            throw new MojoFailureException( e.getMessage(), e );
        }
    }

    private void run()
        throws ExecutionException
    {
        // Prepare an execution.
        Execution execution = ( failOnError ) ? new FailOnErrorExecution() : new NeverFailExecution( getLog() );
        // Maven does not trim the values of lists set with a user property.
        execution.setAlgorithms( algorithms.stream().map( String::trim ).collect( Collectors.toList() ) );
        execution.setFiles( getFilesToProcess() );
        execution.setFailIfNoFiles(isFailIfNoFiles());
        execution.setFailIfNoAlgorithms(failIfNoAlgorithms);
        execution.setFailIfNoTargets(failIfNoTargets);
        if ( !quiet )
        {
            execution.addTarget( new MavenLogTarget( getLog() ) );
        }
        if ( includeRelativePath )
        {
                execution.setSubPath( relativeSubPath );
        } else {
                execution.setSubPath( null );
        }
        if ( isIndividualFiles() )
        {
            File outputDirectory = null;
            String directory = getIndividualFilesOutputDirectory();
            if ( directory != null && !directory.isEmpty() )
            {
                outputDirectory = FileUtils.resolveFile( new File( project.getBuild().getDirectory() ),
                                                         directory );
            }
            execution.addTarget( new OneHashPerFileTarget( encoding, outputDirectory, createArtifactListeners(), getChecksumFileFormat()) );
        }
        if ( isCsvSummary() )
        {
            execution.addTarget( new CsvSummaryFileTarget(
                FileUtils.resolveFile( new File( project.getBuild().getDirectory() ), getCsvSummaryFile() ),
                encoding, createArtifactListeners()) );
        }
        if ( isXmlSummary() )
        {
            execution.addTarget( new XmlSummaryFileTarget(
                FileUtils.resolveFile( new File( project.getBuild().getDirectory() ), getXmlSummaryFile() ),
                encoding, createArtifactListeners()) );
        }
        if ( isShasumSummary() )
        {
            execution.addTarget( new ShasumSummaryFileTarget(
                FileUtils.resolveFile( new File( project.getBuild().getDirectory() ), getShasumSummaryFile() ), encoding, createArtifactListeners()) );
        }

        // Run the execution.
        execution.run();
    }

    private Iterable<? extends ArtifactListener> createArtifactListeners() {
        if (!attachChecksums) {
            return Collections.emptyList();
        }
        return Collections.singletonList(new ArtifactAttacher(project, projectHelper));
    }

    /**
     * Build the list of files from which digests should be generated.
     *
     * @return the list of files that should be processed.
     * @throws ExecutionException if the list of files can not be determined.
     */
    protected abstract List<ChecksumFile> getFilesToProcess()
        throws ExecutionException;

    /**
     * <p>isIndividualFiles.</p>
     *
     * @return a boolean
     */
    protected abstract boolean isIndividualFiles();

    /**
     * Get the format of the individual checksum files.
     *
     * @return the format of the individual checksum files.
     * @throws ExecutionException if the configured format is not supported.
     */
    protected ChecksumFileFormat getChecksumFileFormat()
        throws ExecutionException
    {
        return ChecksumFileFormat.PLAIN;
    }

    /**
     * Parse the format of the individual checksum files.
     *
     * @param outputFormat the configured format.
     * @return the format.
     * @throws ExecutionException if the configured format is not supported.
     */
    static ChecksumFileFormat parseFormat( String outputFormat )
        throws ExecutionException
    {
        try
        {
            return ChecksumFileFormat.of( outputFormat );
        }
        catch ( IllegalArgumentException e )
        {
            throw new ExecutionException( e.getMessage() );
        }
    }

    /**
     * <p>getIndividualFilesOutputDirectory.</p>
     *
     * @return a {@link java.lang.String} object
     */
    protected abstract String getIndividualFilesOutputDirectory();

    /**
     * <p>isCsvSummary.</p>
     *
     * @return a boolean
     */
    protected abstract boolean isCsvSummary();

    /**
     * <p>getCsvSummaryFile.</p>
     *
     * @return a {@link java.lang.String} object
     */
    protected abstract String getCsvSummaryFile();

    /**
     * <p>isXmlSummary.</p>
     *
     * @return a boolean
     */
    protected abstract boolean isXmlSummary();

    /**
     * <p>getXmlSummaryFile.</p>
     *
     * @return a {@link java.lang.String} object
     */
    protected abstract String getXmlSummaryFile();

    /**
     * <p>isShasumSummary.</p>
     *
     * @return a boolean
     */
    protected abstract boolean isShasumSummary();

    /**
     * <p>getShasumSummaryFile.</p>
     *
     * @return a {@link java.lang.String} object
     */
    protected abstract String getShasumSummaryFile();

    /**
     * <p>isFailIfNoFiles.</p>
     *
     * @return a boolean
     */
    protected boolean isFailIfNoFiles(){
        return defaultFailIfNoFiles;
    }
}
