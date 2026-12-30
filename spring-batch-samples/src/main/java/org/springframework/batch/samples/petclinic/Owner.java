/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.samples.petclinic;

public record Owner(int id, String firstname, String lastname, String address, String city, String telephone) {
}
