package com.gossamercms.events.handlers;

import com.gossamercms.events.data.EventSessionLocationsDbService;
import com.gossamercms.events.dtos.EventSessionLocationDto;
import com.gossamercms.events.models.EventSessionLocation;
import com.gossamercms.mvc.annotations.ModuleHandler;
import com.gossamercms.mvc.handlers.BaseHandler;

@ModuleHandler
public class EventSessionLocationsHandler extends BaseHandler<EventSessionLocation, EventSessionLocationDto> {

    public EventSessionLocationsHandler(EventSessionLocationsDbService db) {
        super(db);
    }
}
