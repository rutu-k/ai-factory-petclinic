/*
 * Copyright 2012-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.samples.petclinic.owner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledInNativeImage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Tests for the visit summary (visit count and last visit date) on the owner details
 * page, spec 001 (stories 001-s1 .. 001-s4).
 */
@WebMvcTest(OwnerController.class)
@DisabledInNativeImage
@DisabledInAotMode
class OwnerVisitSummaryTests {

	private static final int OWNER_ID = 1;

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private OwnerRepository owners;

	private Owner owner() {
		Owner owner = new Owner();
		owner.setId(OWNER_ID);
		owner.setFirstName("George");
		owner.setLastName("Franklin");
		owner.setAddress("110 W. Liberty St.");
		owner.setCity("Madison");
		owner.setTelephone("6085551023");
		return owner;
	}

	private Pet pet(Owner owner, int id, String name, LocalDate... visitDates) {
		Pet pet = new Pet();
		PetType dog = new PetType();
		dog.setName("dog");
		pet.setType(dog);
		pet.setId(id);
		pet.setName(name);
		pet.setBirthDate(LocalDate.of(2020, 1, 1));
		int visitId = id * 100;
		for (LocalDate date : visitDates) {
			Visit visit = new Visit();
			visit.setId(visitId++);
			visit.setDate(date);
			visit.setDescription("checkup");
			pet.getVisits().add(visit);
		}
		owner.addPet(pet);
		return pet;
	}

	private String render(Owner owner) throws Exception {
		given(this.owners.findById(OWNER_ID)).willReturn(Optional.of(owner));
		return this.mockMvc.perform(get("/owners/{id}", OWNER_ID))
			.andExpect(status().isOk())
			.andExpect(view().name("owners/ownerDetails"))
			.andReturn()
			.getResponse()
			.getContentAsString();
	}

	private List<String> values(String html, String cssClass) {
		Matcher m = Pattern.compile("<dd class=\"" + cssClass + "\">([^<]*)</dd>").matcher(html);
		List<String> found = new java.util.ArrayList<>();
		while (m.find()) {
			found.add(m.group(1));
		}
		return found;
	}

	/** Proves FR-01, FR-03 (AC-1): count per pet equals its own visits. */
	@Test
	void showsVisitCountPerPet() throws Exception {
		Owner owner = owner();
		pet(owner, 1, "Max", LocalDate.of(2024, 1, 1), LocalDate.of(2024, 2, 1), LocalDate.of(2024, 3, 1));
		pet(owner, 2, "Bella", LocalDate.of(2024, 5, 5));

		assertThat(values(render(owner), "visit-count")).containsExactly("3", "1");
	}

	/** Proves FR-02 (AC-2): pet without visits shows 0. */
	@Test
	void showsZeroWhenNoVisits() throws Exception {
		Owner owner = owner();
		pet(owner, 1, "Max");

		assertThat(values(render(owner), "visit-count")).containsExactly("0");
	}

	/** Proves FR-04 (AC-3): latest date is shown regardless of storage order. */
	@Test
	void showsLatestVisitDateWhenStoredOutOfOrder() throws Exception {
		Owner owner = owner();
		pet(owner, 1, "Max", LocalDate.of(2024, 3, 1), LocalDate.of(2025, 7, 9), LocalDate.of(2023, 12, 31));

		assertThat(values(render(owner), "last-visit-date")).containsExactly("2025-07-09");
	}

	/** Proves FR-05 (AC-4): date is formatted yyyy-MM-dd. */
	@Test
	void formatsLastVisitDateAsIsoDate() throws Exception {
		Owner owner = owner();
		pet(owner, 1, "Max", LocalDate.of(2024, 3, 5));

		assertThat(values(render(owner), "last-visit-date")).containsExactly("2024-03-05");
	}

	/** Proves FR-06 (AC-5): dash shown when there are no visits. */
	@Test
	void showsDashWhenNoVisits() throws Exception {
		Owner owner = owner();
		pet(owner, 1, "Max");

		assertThat(values(render(owner), "last-visit-date")).containsExactly("-");
	}

	/** Proves FR-07 (AC-6): pets keep their existing order. */
	@Test
	void petOrderIsUnchanged() throws Exception {
		Owner owner = owner();
		pet(owner, 1, "Zed");
		pet(owner, 2, "Alpha");
		pet(owner, 3, "Mid");

		String html = render(owner);
		assertThat(html.indexOf("Zed")).isLessThan(html.indexOf("Alpha"));
		assertThat(html.indexOf("Alpha")).isLessThan(html.indexOf("Mid"));
	}

	/** Proves FR-08 (AC-6): existing content and actions remain present. */
	@Test
	void existingContentIsPreserved() throws Exception {
		Owner owner = owner();
		pet(owner, 1, "Max", LocalDate.of(2024, 3, 5));

		String html = render(owner);
		assertThat(html).contains("George Franklin")
			.contains("110 W. Liberty St.")
			.contains("Madison")
			.contains("6085551023")
			.contains("Max")
			.contains("2020-01-01")
			.contains("dog")
			.contains("2024-03-05")
			.contains("checkup")
			.contains("href=\"1/edit\"")
			.contains("href=\"1/pets/new\"")
			.contains("href=\"1/pets/1/edit\"")
			.contains("href=\"1/pets/1/visits/new\"");
	}

	/** Proves FR-09 (AC-7): owner with no pets renders with no summary. */
	@Test
	void ownerWithoutPetsRendersWithoutSummary() throws Exception {
		String html = render(owner());

		assertThat(html).doesNotContain("visit-count").doesNotContain("last-visit-date");
	}

	/** Proves FR-01, FR-02, FR-04, FR-06 on the model. */
	@Test
	void petSummaryMethods() {
		Pet pet = new Pet();
		assertThat(pet.getVisitCount()).isZero();
		assertThat(pet.getLastVisitDate()).isNull();

		Visit v1 = new Visit();
		v1.setDate(LocalDate.of(2024, 1, 1));
		Visit v2 = new Visit();
		v2.setDate(LocalDate.of(2022, 1, 1));
		pet.addVisit(v1);
		pet.addVisit(v2);
		assertThat(pet.getVisitCount()).isEqualTo(2);
		assertThat(pet.getLastVisitDate()).isEqualTo(LocalDate.of(2024, 1, 1));
	}

	/** Negative test, FR-04: a visit with a null date is ignored, not an error. */
	@Test
	void visitWithNullDateIsIgnoredForLastVisit() {
		Pet pet = new Pet();
		Visit dated = new Visit();
		dated.setDate(LocalDate.of(2024, 1, 1));
		Visit undated = new Visit();
		undated.setDate(null);
		pet.addVisit(dated);
		pet.addVisit(undated);

		assertThat(pet.getLastVisitDate()).isEqualTo(LocalDate.of(2024, 1, 1));
	}

	/** Negative test, FR-01: an unknown owner id is rejected and no page is rendered. */
	@Test
	void unknownOwnerIsRejected() {
		given(this.owners.findById(99)).willReturn(Optional.empty());

		assertThatThrownBy(() -> this.mockMvc.perform(get("/owners/{id}", 99)))
			.hasRootCauseInstanceOf(IllegalArgumentException.class);
	}

}
