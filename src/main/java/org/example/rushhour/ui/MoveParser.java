package org.example.rushhour.ui;

import org.example.rushhour.model.Board;
import org.example.rushhour.model.Move;
import org.example.rushhour.model.Orientation;
import org.example.rushhour.model.Position;
import org.example.rushhour.model.Vehicle;

import java.util.Optional;

/**
 * Parses user command-line strings into domain Move instances.
 */
public class MoveParser {

    /**
 * The most recent raw string received for parsing.
 */
    private String lastRawInput;

    /**
 * The error explanation if the most recent parsing attempt failed.
 */
    private String lastError;

    /**
 * Constructs a new MoveParser with empty initial state.
 */
    public MoveParser() {
        this.lastRawInput = null;
        this.lastError = null;
    }

    /**
 * Parses a raw text line against the active game Board.
 * @param input the user's input line
 * @param board the active board used to look up vehicle orientations and bounds
 * @return a valid Move object, or null if parsing failed
 */
    public Move parse(String input, Board board) {
        this.lastRawInput = input;
        this.lastError = null;

        if (input == null || input.trim().isEmpty()) {
            this.lastError = "Input line is empty";
            return null;
        }

        String[] tokens = input.trim().split("\\s+");

        // Format 4: "<id> <signed_delta>" e.g. "A +2" or "A -1"
        if (tokens.length == 2 && (tokens[1].startsWith("+") || tokens[1].startsWith("-"))) {
            return parseSignedDeltaFormat(tokens[0], tokens[1], board);
        }

        // Formats 1, 2, 3: "<id_or_coord> <direction> <steps>"
        if (tokens.length == 3) {
            return parseDirectionalFormat(tokens[0], tokens[1], tokens[2], board);
        }

        this.lastError = "Invalid command format. Expected: <id> <direction> <steps> (e.g. 'A right 2')";
        return null;
    }

    /**
 * Parses the directional format: identifier/coordinate, direction keyword, and step count.
 * @param targetToken vehicle id or cell coordinate
 * @param dirToken    direction string ('left', 'right', 'up', 'down', 'l', 'r', 'u', 'd')
 * @param stepToken   positive integer step count
 * @param board       active board for vehicle resolution
 * @return constructed Move, or null if invalid
 */
    private Move parseDirectionalFormat(String targetToken, String dirToken, String stepToken, Board board) {
        Vehicle vehicle = resolveVehicle(targetToken, board);
        if (vehicle == null) {
            return null;
        }

        int steps;
        try {
            steps = Integer.parseInt(stepToken);
            if (steps <= 0) {
                this.lastError = "Step count must be a positive integer, got: " + steps;
                return null;
            }
        } catch (NumberFormatException e) {
            this.lastError = "Invalid step count: '" + stepToken + "' (must be an integer)";
            return null;
        }

        Integer delta = computeDelta(vehicle, dirToken.toLowerCase(), steps);
        if (delta == null) {
            return null;
        }

        return new Move(vehicle, delta);
    }

    /**
 * Parses the signed delta format: identifier and signed integer (e.
 * @param idToken    vehicle id
 * @param deltaToken signed delta string
 * @param board      active board for vehicle resolution
 * @return constructed Move, or null if invalid
 */
    private Move parseSignedDeltaFormat(String idToken, String deltaToken, Board board) {
        Vehicle vehicle = resolveVehicle(idToken, board);
        if (vehicle == null) {
            return null;
        }

        int delta;
        try {
            delta = Integer.parseInt(deltaToken);
            if (delta == 0) {
                this.lastError = "Delta cannot be 0";
                return null;
            }
        } catch (NumberFormatException e) {
            this.lastError = "Invalid signed delta: '" + deltaToken + "'";
            return null;
        }

        return new Move(vehicle, delta);
    }

    /**
 * Resolves a token to a Vehicle on the board, checking both direct ID lookup and coordinate-based occupancy lookup.
 * @param token vehicle ID (e.g. 'A', '1') or coordinate (e.g. 'b2')
 * @param board board containing vehicles
 * @return the resolved Vehicle, or null if not found
 */
    private Vehicle resolveVehicle(String token, Board board) {
        // Try lookup by vehicle ID (single character)
        if (token.length() == 1) {
            char id = token.charAt(0);
            // Check uppercase or direct character match
            Optional<Vehicle> vOpt = board.getVehicleById(id);
            if (vOpt.isEmpty() && Character.isLowerCase(id)) {
                vOpt = board.getVehicleById(Character.toUpperCase(id));
            }
            if (vOpt.isPresent()) {
                return vOpt.get();
            }
        }

        // Try lookup by coordinate (e.g., "b2" or "j4")
        try {
            Position pos = CoordinateParser.parseCoordinate(token);
            if (board.inBounds(pos)) {
                char occupant = board.getCell(pos.row(), pos.col());
                if (occupant != '\0') {
                    Optional<Vehicle> vOpt = board.getVehicleById(occupant);
                    if (vOpt.isPresent()) {
                        return vOpt.get();
                    }
                }
            }
        } catch (IllegalArgumentException ignored) {
            // Not a coordinate either
        }

        this.lastError = "No vehicle found matching identifier or coordinate: '" + token + "'";
        return null;
    }

    /**
 * Computes the signed integer delta based on the vehicle's orientation and requested direction.
 * @param v     the vehicle
 * @param dir   direction keyword in lowercase ('right', 'r', 'left', 'l', 'up', 'u', 'down', 'd')
 * @param steps absolute step count
 * @return signed delta, or null if direction is incompatible with orientation
 */
    private Integer computeDelta(Vehicle v, String dir, int steps) {
        boolean isHorizontal = v.getOrientation() == Orientation.HORIZONTAL;

        if (isHorizontal) {
            if (dir.equals("right") || dir.equals("r") || dir.equals("east") || dir.equals("e")) {
                return steps;
            } else if (dir.equals("left") || dir.equals("l") || dir.equals("west") || dir.equals("w")) {
                return -steps;
            } else if (dir.equals("up") || dir.equals("u") || dir.equals("down") || dir.equals("d")) {
                this.lastError = "Vehicle " + v.getId() + " is HORIZONTAL and cannot move up or down";
                return null;
            }
        } else {
            if (dir.equals("down") || dir.equals("d") || dir.equals("south") || dir.equals("s")) {
                return steps;
            } else if (dir.equals("up") || dir.equals("u") || dir.equals("north") || dir.equals("n")) {
                return -steps;
            } else if (dir.equals("right") || dir.equals("r") || dir.equals("left") || dir.equals("l")) {
                this.lastError = "Vehicle " + v.getId() + " is VERTICAL and cannot move left or right";
                return null;
            }
        }

        this.lastError = "Unknown direction '" + dir + "'. Valid directions: right, left, up, down";
        return null;
    }

    /**
 * Returns the explanation of the most recent parsing failure.
 * @return error description string, or null if no error occurred
 */
    public String getLastError() {
        return lastError;
    }

    /**
 * Returns the raw input string passed into the most recent call to.
 * @return raw input string, or null if parse has not been called
 */
    public String getLastRawInput() {
        return lastRawInput;
    }
}
