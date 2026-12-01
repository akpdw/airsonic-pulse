/*
  This file is part of Airsonic.

  Airsonic is free software: you can redistribute it and/or modify
  it under the terms of the GNU General Public License as published by
  the Free Software Foundation, either version 3 of the License, or
  (at your option) any later version.

  Airsonic is distributed in the hope that it will be useful,
  but WITHOUT ANY WARRANTY; without even the implied warranty of
  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
  GNU General Public License for more details.

  You should have received a copy of the GNU General Public License
  along with Airsonic.  If not, see <http://www.gnu.org/licenses/>.

  Copyright 2026 (C) Airsonic Authors
  Based upon Subsonic, Copyright 2009 (C) Sindre Mehus
*/
package org.airsonic.player.service.upnp;

import org.airsonic.player.util.Util;
import org.jupnp.support.model.BrowseResult;
import org.jupnp.support.model.DIDLContent;
import org.jupnp.support.model.SortCriterion;
import org.jupnp.support.model.container.Container;
import org.jupnp.support.model.container.StorageFolder;

import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * @author Allen Petersen
 * @author Sindre Mehus
 * @version $Id$
 */
public abstract class AlphaUpnpContentProcessor<T extends Object, U extends Object> extends UpnpContentProcessor<T, U> {

    /**
     * Browses the top-level content of a type.  In this case checks for the size
     * of the results and if it's over a certain size will divide up the results
     * by first letter.
     */
    public BrowseResult browseRoot(String filter, long firstResult, long maxResults, SortCriterion[] orderBy) throws Exception {
        DIDLContent didl = new DIDLContent();
        List<T> allItems = getAllItems();
        if (filter != null) {
            // filter items (not implemented yet)
        }
        if (orderBy != null) {
            // sort items (not implemented yet)
        }
        int size = 0;
        if (allItems != null && allItems.size() < 500) {
            List<T> selectedItems = Util.subList(allItems, firstResult, maxResults);

            for (T item : selectedItems) {
                addItem(didl, item);
            }
            size = allItems.size();
        } else {
            SortedMap<String, List<T>> indexMap = getSortedItemMap();
            for (Map.Entry<String, List<T>> key: indexMap.entrySet()) {
                addAlphaIndexEntry(didl, key.getKey(), key.getValue().size());
            }
            size = indexMap.size();
        }
        return createBrowseResult(didl, didl.getCount(), size);
    }

    public void addAlphaIndexEntry(DIDLContent didl, String id, int size) {
        didl.addContainer(createAlphaIndexContainer(id, size));
    }

    public SortedMap<String, List<T>> getSortedItemMap() throws Exception {
        TreeMap<String, List<T>> tm = new TreeMap<>();
        List<T> allItems = getAllItems();
        tm.putAll(allItems.stream().collect(Collectors.groupingBy(t -> getIndexFirstLetter(t))));
        return tm;
    }

    /**
     * Browses metadata for a child.
     */
    public BrowseResult browseObjectMetadata(String id) throws Exception {
        if (id.matches("^[#a-z]$")) {
            SortedMap<String, List<T>> indexMap = getSortedItemMap();
            List<T> itemList = indexMap.get(id);
            DIDLContent didl = new DIDLContent();
            addAlphaIndexEntry(didl, id, itemList.size());
            return createBrowseResult(didl, 1, 1);
        } else {
            T item = getItemById(id);
            DIDLContent didl = new DIDLContent();
            addItem(didl, item);
            return createBrowseResult(didl, 1, 1);
        }
    }

    /**
     * Browses a child of the container.
     */
    public BrowseResult browseObject(String id, String filter, long firstResult, long maxResults, SortCriterion[] orderBy) throws Exception {
        if (id.matches("^[#a-z]$")) {
            System.out.println("matching " + id);
            SortedMap<String, List<T>> indexMap = getSortedItemMap();
            List<T> itemList = indexMap.get(id);
            DIDLContent didl = new DIDLContent();
            if (filter != null) {
                // filter items (not implemented yet)
            }
            if (orderBy != null) {
                // sort items (not implemented yet)
            }
            List<T> selectedChildren = Util.subList(itemList, firstResult, maxResults);

            for (T child : selectedChildren) {
                addItem(didl, child);
            }
            return createBrowseResult(didl, selectedChildren.size(), itemList.size());
        } else {
            T item = getItemById(id);
            List<U> allChildren = getChildren(item);
            if (filter != null) {
                // filter items (not implemented yet)
            }
            if (orderBy != null) {
                // sort items (not implemented yet)
            }
            List<U> selectedChildren = Util.subList(allChildren, firstResult, maxResults);

            DIDLContent didl = new DIDLContent();
            for (U child : selectedChildren) {
                addChild(didl, child);
            }
            return createBrowseResult(didl, selectedChildren.size(), allChildren.size());
        }
    }

    public Container createAlphaIndexContainer(String id, int childCount) {
        Container returnValue = new StorageFolder();
        returnValue.setChildCount(childCount);
        returnValue.setId(getRootId() + DispatchingContentDirectory.SEPARATOR + id);
        returnValue.setParentID(getRootId());
        returnValue.setTitle(id.toUpperCase() + " (" + childCount + " " + getRootTitle() + ")");
        return returnValue;
    }

    public abstract String getIndexFirstLetter(T item);

}