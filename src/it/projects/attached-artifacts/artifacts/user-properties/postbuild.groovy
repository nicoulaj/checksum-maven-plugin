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
  PostBuildScriptHelper helper = new PostBuildScriptHelper( basedir, localRepositoryPath, context )

  String name = 'attached-artifacts.artifacts.user-properties-1.0-SNAPSHOT'
  String repo = 'io/github/nicoulaj/maven/plugins/checksum/test/projects/attached-artifacts.artifacts.user-properties/1.0-SNAPSHOT/'
  helper.assertFileIsNotEmpty( 'target/' + name + '-sources.jar.sha1' )
  helper.assertFileIsNotEmpty( 'target/' + name + '-sources.jar.sha512' )
  helper.assertFileDoesNotExist( 'target/' + name + '-sources.jar.sha256' )
  helper.assertFileDoesNotExist( 'target/' + name + '.jar.sha512' )
  helper.assertFileDoesNotExist( 'target/' + name + '-src.zip.sha512' )
  helper.assertFileContains( 'target/artifacts-checksums.csv', name + '-sources.jar' )
  helper.assertFileIsNotEmptyInLocalRepo( repo + name + '-sources.jar.sha512' )
  helper.assertBuildLogDoesNotContain( '- SHA-512 :' )
}
catch ( Exception e )
{
  System.err.println( e.getMessage() )
  return false;
}
