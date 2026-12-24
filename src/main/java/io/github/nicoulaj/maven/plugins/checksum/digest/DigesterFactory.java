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
package io.github.nicoulaj.maven.plugins.checksum.digest;

import io.github.nicoulaj.maven.plugins.checksum.Constants;
import org.bouncycastle.jce.provider.BouncyCastleProvider;

import java.security.NoSuchAlgorithmException;
import java.security.Provider;
import java.util.HashMap;
import java.util.Map;

/**
 * Singleton class used to get instances of {@link io.github.nicoulaj.maven.plugins.checksum.digest.FileDigester}.
 *
 * <p>Each {@link io.github.nicoulaj.maven.plugins.checksum.digest.FileDigester} object is a singleton itself.</p>
 *
 * @author <a href="mailto:julien.nicoulaud@gmail.com">Julien Nicoulaud</a>
 * @see FileDigester
 * @since 1.0
 */
public class DigesterFactory
{
    /**
     * The instance of {@link io.github.nicoulaj.maven.plugins.checksum.digest.DigesterFactory}.
     */
    private static DigesterFactory instance;

    /**
     * The provider of the algorithms not supported by the JVM.
     */
    private final Provider bouncyCastle = new BouncyCastleProvider();

    /**
     * The map (algorithm, digester).
     */
    protected Map<String, FileDigester> digesters = new HashMap<>( Constants.SUPPORTED_ALGORITHMS.length );

    /**
     * Build a new {@link io.github.nicoulaj.maven.plugins.checksum.digest.DigesterFactory}.
     *
     * @see #getInstance()
     */
    private DigesterFactory()
    {
    }

    /**
     * Get the instance of {@link io.github.nicoulaj.maven.plugins.checksum.digest.DigesterFactory}.
     *
     * @return the only instance of {@link io.github.nicoulaj.maven.plugins.checksum.digest.DigesterFactory}.
     */
    public static synchronized DigesterFactory getInstance()
    {
        if ( instance == null )
        {
            instance = new DigesterFactory();
        }
        return instance;
    }

    /**
     * Get an instance of {@link io.github.nicoulaj.maven.plugins.checksum.digest.FileDigester} for the given checksum algorithm.
     *
     * @param algorithm the target checksum algorithm.
     * @return an instance of {@link io.github.nicoulaj.maven.plugins.checksum.digest.FileDigester}.
     * @throws java.security.NoSuchAlgorithmException if the checksum algorithm is not supported or invalid.
     * @see FileDigester
     */
    public synchronized FileDigester getFileDigester( String algorithm )
        throws NoSuchAlgorithmException
    {
        FileDigester digester = digesters.get( algorithm );

        if ( digester == null )
        {
            // Algorithms with custom digesters
            if ( CRC32FileDigester.ALGORITHM.equals( algorithm ) )
            {
                digester = new CRC32FileDigester();
            }

            else if ( CksumFileDigester.ALGORITHM.equals( algorithm ) )
            {
                digester = new CksumFileDigester();
            }

            // Default case: try to use Java Security providers.
            else
            {
                // Try with the providers registered in the JVM.
                try
                {
                    digester = new MessageDigestFileDigester( algorithm, null );
                }
                catch ( NoSuchAlgorithmException e )
                {
                    // Fall back on Bouncy Castle, without registering it: the JVM is shared with the rest of the build.
                    digester = new MessageDigestFileDigester( algorithm, bouncyCastle );
                }
            }

            digesters.put( algorithm, digester );
        }

        return digester;
    }
}
