package org.group;

public class boardentry {
        private String flightNumber;
        private String airline;
        private String originName;
        private String originCode;
        private String destinationName;
        private String destinationCode;
        private String scheduled;
        private String estimated;
        private Integer delay;
        private String status;
        private String terminal;
        private String gate;
        private String aircraftId;
        private boolean codeshare;

        public boardentry(String flightNumber, String airline, String originName, String originCode, String destinationName, String destinationCode, String scheduled, String estimated, Integer delay, String status, String terminal, String gate, String aircraftId, boolean codeshare) {
            this.flightNumber = flightNumber;
            this.airline = airline;
            this.originName = originName;
            this.originCode = originCode;
            this.destinationName = destinationName;
            this.destinationCode = destinationCode;
            this.scheduled = scheduled;
            this.estimated = estimated;
            this.delay = delay;
            this.status = status;
            this.terminal = terminal;
            this.gate = gate;
            this.aircraftId = aircraftId;
            this.codeshare = codeshare;
        }

        public String getFlightNumber() {
            return flightNumber;
        }
        public String getAirline() {
            return airline;
        }public String getOriginName() {
            return originName;
        }public String getOriginCode() {
            return originCode;
        }public String getDestinationName() {
            return destinationName;
        }
        public String getDestinationCode() {
            return destinationCode;
        }public String getScheduled() {
            return scheduled;
        }
        public String getEstimated() {
            return estimated;
        }
        public Integer getDelay() {
            return delay;
        }
        public String getStatus() {
            return status;
        }
        public String getTerminal() {
            return terminal;
        }
        public String getGate() {
            return gate;
        }
        public String getAircraftId() {
            return aircraftId;
        }
        public boolean isCodeshare() {
            return codeshare;
        }
    }

