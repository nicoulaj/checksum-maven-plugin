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
import io.github.nicoulaj.maven.plugins.checksum.Constants
import io.github.nicoulaj.maven.plugins.checksum.test.integration.PostBuildScriptHelper

try
{
  // Instantiate a helper.
  PostBuildScriptHelper helper = new PostBuildScriptHelper( basedir, localRepositoryPath, context )

  // Fail if there are warnings
  helper.assertBuildLogDoesNotContain('[WARNING]')
  helper.assertBuildLogDoesNotContain('[ERROR]')

  // Fail if no traces of checksum-maven-plugin invocation.
  helper.assertBuildLogContains( "checksum-maven-plugin" );

  // Assert the file has been created.
  helper.assertFileIsNotEmpty( "target/dependencies-checksums.csv" )

  // Check there is an occurence of each algorithm.
  for ( String algorithm in Constants.DEFAULT_EXECUTION_ALGORITHMS )
  {
    helper.assertFileContains( "target/dependencies-checksums.csv", algorithm )
  }

  // Check there is a line for each dependency.
  helper.assertFileContains( "target/dependencies-checksums.csv", "maven-plugin-api-2.2.0.jar" )
  helper.assertFileContains( "target/dependencies-checksums.csv", "maven-project-2.2.0.jar" )
  helper.assertFileContains( "target/dependencies-checksums.csv", "plexus-classworlds-2.9.0.jar" )
  helper.assertFileContains( "target/dependencies-checksums.csv", "junit-4.13.1.jar" )

  // Transitive dependencies are included by default.
  helper.assertFileContains( "target/dependencies-checksums.csv", "hamcrest-core-1.3.jar" )

}
catch ( Exception e )
{
  System.err.println( e.getMessage() )
  return false;
}
