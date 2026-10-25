package ormapping.persistence;

import ormapping.model.EventFormat;

public record EventOverview(EventFormat format, String title, String room, int seats) {
}
