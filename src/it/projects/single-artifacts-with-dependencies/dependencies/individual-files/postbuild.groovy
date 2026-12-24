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
import io.github.nicoulaj.maven.plugins.checksum.digest.DigesterFactory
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

  // Check there is an occurence of each algorithm.
  for ( String algorithm in Constants.DEFAULT_EXECUTION_ALGORITHMS )
  {
    String extension = DigesterFactory.getInstance().getFileDigester( algorithm ).getFileExtension()
    helper.assertFileIsNotEmpty( "target/maven-plugin-api-2.2.0.jar" + extension );
    helper.assertFileIsNotEmpty( "target/maven-project-2.2.0.jar" + extension );
    helper.assertFileIsNotEmpty( "target/plexus-classworlds-2.9.0.jar" + extension );
    helper.assertFileIsNotEmpty( "target/junit-4.13.1.jar" + extension );
  }

}
catch ( Exception e )
{
  System.err.println( e.getMessage() )
  return false;
}
