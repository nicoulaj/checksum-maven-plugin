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
import io.github.nicoulaj.maven.plugins.checksum.test.integration.PostBuildScriptHelper

try
{
  // Instantiate a helper.
  PostBuildScriptHelper helper = new PostBuildScriptHelper( basedir, localRepositoryPath, context )

  // The deprecated appendFilename parameter still works.
  helper.assertBuildLogContains( "Parameter 'appendFilename' is deprecated" )
  helper.assertFileContains( "target/issue-48-1.0-SNAPSHOT.jar.sha256", "  issue-48-1.0-SNAPSHOT.jar" )
  helper.assertBuildLogDoesNotContain('[ERROR]')

  // Fail if no traces of checksum-maven-plugin invocation.
  helper.assertBuildLogContains( "checksum-maven-plugin" );

  // Check files have been created and are not empty.
  helper.assertFileIsNotEmpty( "target/issue-48-1.0-SNAPSHOT.jar.md5" )
  helper.assertFileIsNotEmpty( "target/issue-48-1.0-SNAPSHOT.jar.sha1" )
  helper.assertFileIsNotEmpty( "target/issue-48-1.0-SNAPSHOT.jar.sha256" )

  // Check files have been installed.
  helper.assertFileIsNotEmptyInLocalRepo( "io/github/nicoulaj/maven/plugins/checksum/test/projects/issue-48/1.0-SNAPSHOT/issue-48-1.0-SNAPSHOT.jar.sha256" )

  // Check files have been deployed.
  helper.assertFileExists( "target/deploy-repository/io/github/nicoulaj/maven/plugins/checksum/test/projects/issue-48/1.0-SNAPSHOT", "issue-48-1.0-*.sha256" )

}
catch ( Exception e )
{
  System.err.println( e.getMessage() )
  return false;
}
