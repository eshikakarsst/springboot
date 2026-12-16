# Lab 02 viva notes

**What did you build?** A directory of campus lending desks and the individual items each manages. One camera listing means one physical camera, not a quantity.

**Trace a request.** POST /api/listings → EquipmentItemController.create validates a create DTO → EquipmentItemService.create finds the owner, maps fields and calls save → JPA inserts the row → the service returns a response DTO with id and ownerId. The controller returns 201.

**Why ManyToOne?** Many equipment rows can point to one desk. The owner_id foreign key is on the equipment table. We can query by owner without storing a second list in the profile Java class.

**Why a DTO?** It separates the public JSON from database objects. A client supplies ownerId, not an editable desk object. Only responses expose generated IDs.

**PUT vs PATCH?** PUT replaces every editable field. PATCH changes only non-null fields. Both load the existing entity first, so its ID stays the same.

**How does search work?** @ElementCollection stores strings belonging to each entity. JPQL joins that collection, compares lowercased values using equality and a bound :tag parameter, and uses distinct to avoid repeated records. No substring matching.

**Why check the desk before listing items?** A real desk with no items returns 200 and []. A nonexistent desk returns 404. A listings query alone cannot distinguish them.

**Why both an email check and a unique column?** The service gives a friendly HTTP 409 for an existing address. The database enforces uniqueness even if a write bypasses the normal check.

**What does @Transactional do?** It keeps service database operations together. A failed owner lookup throws a runtime exception, so an incomplete update rolls back.

**Show persistence:** create the sample, stop the application, restart from the same directory and GET the same ID. H2 stores rows on disk, not just in memory.
