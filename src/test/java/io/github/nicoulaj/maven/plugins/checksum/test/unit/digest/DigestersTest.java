/*
 * checksum-maven-plugin - http://checksum-maven-plugin.nicoulaj.net
 * Copyright © 2010-2021 checksum-maven-plugin contributors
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
package io.github.nicoulaj.maven.plugins.checksum.test.unit.digest;

import io.github.nicoulaj.maven.plugins.checksum.digest.DigesterException;
import io.github.nicoulaj.maven.plugins.checksum.digest.DigesterFactory;
import io.github.nicoulaj.maven.plugins.checksum.digest.FileDigester;
import io.github.nicoulaj.maven.plugins.checksum.test.unit.Constants;
import org.apache.maven.shared.utils.io.FileUtils;
import org.junit.Assert;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.io.File;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Tests for each implementation of {@link io.github.nicoulaj.maven.plugins.checksum.digest.FileDigester}.
 *
 * @author <a href="mailto:julien.nicoulaud@gmail.com">Julien Nicoulaud</a>
 * @see io.github.nicoulaj.maven.plugins.checksum.digest.FileDigester
 * @since 1.0
 * @version $Id: $Id
 */
@RunWith( Parameterized.class )
public class DigestersTest
{
    /**
     * Enable to generate all reference files.
     */
    private static final boolean GENERATE_REFS = false;

    /**
     * The {@link io.github.nicoulaj.maven.plugins.checksum.digest.FileDigester} tested.
     */
    private FileDigester digester;

    /**
     * Rule used to specify per-test expected exceptions.
     */
    @Rule
    public ExpectedException exception = ExpectedException.none();

    /**
     * Generate the list of arguments with which the test should be run.
     *
     * @return the list of tested {@link io.github.nicoulaj.maven.plugins.checksum.digest.FileDigester} implementations.
     */
    @Parameterized.Parameters
    public static Collection<Object[]> getTestParameters()
    {
        List<Object[]> data = new ArrayList<>();
        for ( String algorithm : io.github.nicoulaj.maven.plugins.checksum.Constants.SUPPORTED_ALGORITHMS )
        {
            data.add( new String[]{ algorithm } );
        }
        return data;
    }

    /**
     * Build a new {@link io.github.nicoulaj.maven.plugins.checksum.test.unit.digest.DigestersTest}.
     *
     * @param algorithm the target checksum algorithm to run the test for.
     * @throws java.security.NoSuchAlgorithmException should never happen.
     */
    public DigestersTest( String algorithm )
        throws NoSuchAlgorithmException
    {
        this.digester = DigesterFactory.getInstance().getFileDigester( algorithm );
    }

    /**
     * Assert the algorithm name is not null/empty.
     */
    @Test
    public void testAlgorithmNameDefined()
    {
        String algorithmName = digester.getAlgorithm();
        Assert.assertNotNull( "The algorithm name is null.", algorithmName );
        Assert.assertTrue( "The algorithm name is empty.", algorithmName.length() > 0 );
    }

    /**
     * Assert the file name extension is not null/empty.
     */
    @Test
    public void testFilenameExtensionDefined()
    {
        String filenameExtension = digester.getFileExtension();
        Assert.assertNotNull( "The file name extension is null.", filenameExtension );
        Assert.assertTrue( "The file name extension is empty.", filenameExtension.length() > 0 );
    }

    /**
     * Check the calculated checksum for a specific file is valid against a pre-calculated checksum.
     *
     * @throws io.github.nicoulaj.maven.plugins.checksum.digest.DigesterException if there was a problem while calculating the checksum.
     * @throws java.io.IOException       if there was a problem reading the file containing the pre-calculated checksum.
     * @see io.github.nicoulaj.maven.plugins.checksum.digest.FileDigester#calculate(java.io.File)
     * @throws java.security.NoSuchAlgorithmException if any.
     */
    @Test
    public void testCalculate()
        throws DigesterException, NoSuchAlgorithmException, IOException
    {
        List<File> testFiles = FileUtils.getFiles( new File( Constants.SAMPLE_FILES_PATH ), null, null );
        for ( File testFile : testFiles )
        {
            String referenceFile = Constants.SAMPLE_FILES_HASHCODES_PATH + File.separator + testFile.getName()
                + digester.getFileExtension();
            String calculatedHash = digester.calculate( testFile );
            if (GENERATE_REFS)
                FileUtils.fileWrite(referenceFile, calculatedHash);
            String correctHash = FileUtils.fileRead(referenceFile);
            Assert.assertEquals(
                "The calculated " + digester.getAlgorithm() + " hashcode for " + testFile.getName() + " is incorrect.",
                correctHash, calculatedHash );
        }
    }

    /**
     * Check an exception is thrown when attempting to calculate the checksum of a file that does not exist.
     *
     * @throws io.github.nicoulaj.maven.plugins.checksum.digest.DigesterException should always happen.
     * @see io.github.nicoulaj.maven.plugins.checksum.digest.FileDigester#calculate(java.io.File)
     * @throws java.security.NoSuchAlgorithmException if any.
     */
    @Test
    public void testCalculateExceptionThrownOnFileNotFound()
        throws DigesterException, NoSuchAlgorithmException
    {
        exception.expect( DigesterException.class );
        digester.calculate( new File( "some/path/that/does/not/exist" ) );
    }
}
