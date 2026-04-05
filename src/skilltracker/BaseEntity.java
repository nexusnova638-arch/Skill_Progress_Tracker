// WITHOUT BaseEntity — fields duplicated everywhere, WITH BaseEntity — written once, inherited by all

/* OOP principle does BaseEntity demonstrate
 *  Inheritance -all model classes inherit common fields from BaseEntity.
 *  Abstraction — the abstract validate() method defines what must be done without specifying how
 *  Encapsulation — fields are protected and accessed through getters.
 *  */

package skilltracker;

import java.time.LocalDate;


public abstract class BaseEntity { //means it cannot be initialized // new BaseEntity() X
	
	//setter for database integration
	public void setId(int id) {
	    this.id = id;
	}

    protected int id;               
    protected LocalDate createdAt;   

    public abstract boolean validate();// abstract method with no body.|| Defines a contract for validation logic.||
    /*
     * User validates that name, email, and password are not null
     * Skill validates that name is not blank
     * Topic validates that topicName is not blank
     * Session validates that duration and skillId are positive
     * */

    // Getters so other classes can READ these values
    //Getters provide read access to priv/prot fields
    public int getId() {
        return id;
    }

    public LocalDate getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "[id=" + id + "]";  //returns the actual class name at runtime — e.g. "User" or "Skill"
    }
}