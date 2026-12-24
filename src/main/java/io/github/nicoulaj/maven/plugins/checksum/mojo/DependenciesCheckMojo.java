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

import io.github.nicoulaj.maven.plugins.checksum.digest.DigesterException;
import io.github.nicoulaj.maven.plugins.checksum.digest.DigesterFactory;
import io.github.nicoulaj.maven.plugins.checksum.digest.FileDigester;
import io.github.nicoulaj.maven.plugins.checksum.execution.ExecutionException;
import org.apache.maven.artifact.Artifact;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.plugins.annotations.ResolutionScope;
import org.apache.maven.project.MavenProject;
import org.codehaus.plexus.util.FileUtils;

import java.io.File;
import java.security.NoSuchAlgorithmException;
import java.util.*;


/**
 * checks the summary file (csv) against the project dependencies.
 *
 * @author <a href="mailto:gunnar.tjarks@governikus.de">Gunnar Tjarks</a>
 * @since 1.8
 */
@Mojo(
   name = DependenciesCheckMojo.NAME,
   defaultPhase = LifecyclePhase.VERIFY,
   requiresProject = true,
   inheritByDefault = false,
   requiresDependencyResolution = ResolutionScope.TEST,
   threadSafe = true)
public class DependenciesCheckMojo extends AbstractMojo
{

  /**
   * The mojo name.
   */
  public static final String NAME = "check";

  /**
   * The Maven project.
   */
  @Parameter(defaultValue = "${project}", required = true, readonly = true)
  protected MavenProject project;

  /**
   * The name of the summary file. Relative paths are looked up in the project directory, then in the build directory, where
   * the <code>dependencies</code> goal writes it by default.
   */
  @Parameter(property = "csvSummaryFile", defaultValue = "dependencies-checksums.csv")
  protected String csvSummaryFile;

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
  @Parameter
  protected List<String> scopes;

  /**
   * The dependency types to include.
   *
   * <p>All types are included by default.
   *
   * <p>
   * Use the following syntax:
   * <pre>
   * &lt;types&gt;
   *   &lt;type&gt;jar&lt;type&gt;
   *   &lt;type&gt;zip&lt;type&gt;
   * &lt;/types&gt;
   * </pre>
   */
  @Parameter
  protected List<String> types;

  /**
   * Whether to include transitive dependencies, or only direct dependencies. Defaults to true since 2.0.0.
   */
  @Parameter(property = "checksum.transitive", defaultValue = "true")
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
   * Flag used to suppress execution.
   */
  @Parameter(property = "checksum.skip", defaultValue = "false")
  protected boolean skip;

  /**
   * Flag used to allow execution for pom packaging.
   */
  @Parameter(property = "checksum.pom.skip", defaultValue = "true")
  protected boolean pomSkip;

  /** {@inheritDoc} */
  @Override
  public void execute() throws MojoFailureException
  {
    if (skip)
    {
      getLog().info("Skipping checksum:check execution because property checksum.skip is set.");
    }
    else if (pomSkip && skipPackaging("pom"))
    {
      getLog().warn("The goal is skipped due to packaging '" + project.getPackaging() + "'. You can override this using checksum.pom.skip=false property.");
    }
    else
    {
      try
      {
        File summaryFile = findSummaryFile();
        // 1. read summeryFile
        Map<String, List<Map<String, String>>> summaryFileContent = DependenciesSummary.read(summaryFile);

        // 2. dependency check
        checkDependencies(summaryFileContent);
      }
      catch (ExecutionException e)
      {
        getLog().error(e.getMessage());
        throw new MojoFailureException(e.getMessage());
      }
    }
  }

  /**
   * The project directory comes first: it is where a reference file under version control lives, and it must not be shadowed
   * by a file generated during the same build, which would make the check pointless.
   */
  private File findSummaryFile() throws ExecutionException
  {
    File inProject = FileUtils.resolveFile(project.getBasedir(), csvSummaryFile);
    if (inProject.exists())
    {
      return inProject;
    }
    File inBuildDirectory = FileUtils.resolveFile(new File(project.getBuild().getDirectory()), csvSummaryFile);
    if (inBuildDirectory.exists())
    {
      getLog().warn("No reference file at " + inProject + ", using " + inBuildDirectory + " instead. If it was generated by "
                      + "the current build, this check can not detect modified dependencies.");
      return inBuildDirectory;
    }
    throw new ExecutionException("The summary file was not found, neither at " + inProject + " nor at " + inBuildDirectory + ".");
  }

  /**
   * @param packagings the packagings to skip
   * @return {@code true} if the project's packaging is in the given ones.
   */
  private boolean skipPackaging(String... packagings)
  {
    String projectPackaging = project.getPackaging();

    return Arrays.asList(packagings).contains(projectPackaging);
  }

  private void checkDependencies(Map<String, List<Map<String, String>>> summaryFileContent)
    throws ExecutionException
  {
    for ( Artifact artifact : getArtifactsToProcess() )
    {
      if (artifact.getFile() == null)
      {
        throw new ExecutionException("Artifact " + artifact + " has no file, it can not be checked.");
      }
      List<Map<String, String>> candidates = summaryFileContent.get(artifact.getFile().getName());
      if (candidates == null)
      {
        throw new ExecutionException("Artifact " + artifact + " is not in summary file content!");
      }

      // Artifacts with different groupIds can have the same file name, one of the lines must match.
      ExecutionException failure = null;
      for ( Map<String, String> fileHashcodes : candidates )
      {
        try
        {
          for ( Map.Entry<String, String> fileHashcode : fileHashcodes.entrySet() )
          {
            process(fileHashcode.getKey(), artifact, fileHashcode.getValue());
          }
          failure = null;
          break;
        }
        catch (ExecutionException e)
        {
          failure = e;
        }
      }
      if (failure != null)
      {
        throw failure;
      }
    }
  }

  private void process(String algorithm, Artifact artifact, String hash) throws ExecutionException
  {
    File file = artifact.getFile();
    try
    {
      // Calculate the hash for the file/algo
      FileDigester digester = DigesterFactory.getInstance().getFileDigester(algorithm);
      String calculatedHash = digester.calculate(file);
      if (!calculatedHash.equals(hash))
      {
        throw new ExecutionException("The dependency hash value '" + calculatedHash + "' of file '" + file
                                     + "' does not equal the hash value '" + hash
                                     + "' stored in the summary file!");
      }
      getLog().debug(artifact + " (" + file + ") - " + algorithm + " : " + calculatedHash + " = " + hash);
    }
    catch (NoSuchAlgorithmException e)
    {
      throw new ExecutionException("Unsupported algorithm " + algorithm + ".");
    }
    catch (DigesterException e)
    {
      throw new ExecutionException("Unable to calculate " + algorithm + " hash for " + file.getName() + ": "
                                   + e.getMessage());
    }
  }

  private List<Artifact> getArtifactsToProcess()
  {
    List<Artifact> result = new LinkedList<>();

    Set<Artifact> allProjectModules = new HashSet<>();
    allModules(project, allProjectModules);

    Set<Artifact> artifacts = transitive ? project.getArtifacts() : project.getDependencyArtifacts();
    artifacts = DependencyFilters.filter(artifacts, includeGroupIds, excludeGroupIds, includeArtifactIds, excludeArtifactIds);
    for ( Artifact artifact : artifacts )
    {
      if (!allProjectModules.contains(artifact) && (scopes == null || scopes.contains(artifact.getScope()))
          && (types == null || types.contains(artifact.getType())))
      {
        getLog().debug(String.format("check artifact %s", artifact));
        result.add(artifact);
      }
    }

    return result;
  }

  private void allModules(MavenProject mavenProject, Set<Artifact> result)
  {
    if (result.contains(mavenProject.getArtifact()))
    {
      return;
    }
    result.add(mavenProject.getArtifact());

    List<MavenProject> modules = new ArrayList<>();
    if (mavenProject.hasParent())
    {
      modules.add(mavenProject.getParent());
    }

    List<MavenProject> collectedProjects = mavenProject.getCollectedProjects();
    if (collectedProjects != null)
    {
      modules.addAll(collectedProjects);
    }
    for ( MavenProject module : modules )
    {
      allModules(module, result);
    }
  }
}
