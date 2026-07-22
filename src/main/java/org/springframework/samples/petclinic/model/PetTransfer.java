/*
 * Copyright 2002-2013 the original author or authors.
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
package org.springframework.samples.petclinic.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Simple business object representing an audit record of a pet transfer between owners.
 */
@Entity
@Table(name = "pet_transfers")
public class PetTransfer extends BaseEntity {

    @ManyToOne
    @JoinColumn(name = "pet_id")
    private Pet pet;

    @ManyToOne
    @JoinColumn(name = "previous_owner_id")
    private Owner previousOwner;

    @ManyToOne
    @JoinColumn(name = "new_owner_id")
    private Owner newOwner;

    @Column(name = "transfer_date")
    private LocalDateTime transferDate;

    @Column(name = "reason")
    private String reason;

    @Column(name = "future_visits_affected")
    private int futureVisitsAffected;

    public Pet getPet() {
        return this.pet;
    }

    public void setPet(Pet pet) {
        this.pet = pet;
    }

    public Owner getPreviousOwner() {
        return this.previousOwner;
    }

    public void setPreviousOwner(Owner previousOwner) {
        this.previousOwner = previousOwner;
    }

    public Owner getNewOwner() {
        return this.newOwner;
    }

    public void setNewOwner(Owner newOwner) {
        this.newOwner = newOwner;
    }

    public LocalDateTime getTransferDate() {
        return this.transferDate;
    }

    public void setTransferDate(LocalDateTime transferDate) {
        this.transferDate = transferDate;
    }

    public String getReason() {
        return this.reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public int getFutureVisitsAffected() {
        return this.futureVisitsAffected;
    }

    public void setFutureVisitsAffected(int futureVisitsAffected) {
        this.futureVisitsAffected = futureVisitsAffected;
    }

}
