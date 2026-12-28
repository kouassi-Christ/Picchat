package org.thoughtcrime.securesms.groups.v2;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.signal.core.util.Base64;
import org.signal.libsignal.zkgroup.InvalidInputException;
import org.signal.libsignal.zkgroup.groups.GroupMasterKey;
import org.signal.storageservice.storage.protos.groups.GroupInviteLink;
import org.signal.storageservice.storage.protos.groups.local.DecryptedGroup;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

import okio.ByteString;

public final class GroupInviteLinkUrl {

  // Picchat : les liens d'invitation sontpresentes au format picchat.group.
  // On accepte toujours l'ancien format signal.group pour la compatibilite,
  // ainsi que la page d'invitation officielle hebergee sur GitHub Pages.
  private static final String GROUP_URL_HOST     = "picchat.group";
  private static final String GROUP_URL_FALLBACK = "signal.group";
  private static final String PAGES_URL_HOST     = "kouassi-christ.github.io";
  private static final String PAGES_URL_PATH     = "/Picchat/g";
  private static final String GROUP_URL_PREFIX   = "https://" + GROUP_URL_HOST + "/#";

  private final GroupMasterKey    groupMasterKey;
  private final GroupLinkPassword password;
  private final String            url;

  public static GroupInviteLinkUrl forGroup(@NonNull GroupMasterKey groupMasterKey,
                                            @NonNull DecryptedGroup group)
  {
    return new GroupInviteLinkUrl(groupMasterKey, GroupLinkPassword.fromBytes(group.inviteLinkPassword.toByteArray()));
  }

  public static boolean isGroupLink(@NonNull String urlString) {
    return getGroupUrl(urlString) != null;
  }

  /**
   * @return null iff not a group url.
   * @throws InvalidGroupLinkException If group url, but cannot be parsed.
   */
  public static @Nullable GroupInviteLinkUrl fromUri(@NonNull String urlString)
      throws InvalidGroupLinkException, UnknownGroupLinkVersionException
  {
    URI uri = getGroupUrl(urlString);

    if (uri == null) {
      return null;
    }

    try {
      String path = uri.getPath();
      boolean isPagesLink = PAGES_URL_HOST.equalsIgnoreCase(uri.getHost()) &&
                            path != null &&
                            (PAGES_URL_PATH.equals(path) || (PAGES_URL_PATH + "/").equals(path));

      if (!isPagesLink && !"/".equals(path) && path != null && path.length() > 0) {
        throw new InvalidGroupLinkException("No path was expected in uri");
      }

      String encoding = uri.getFragment();

      if (encoding == null || encoding.length() == 0) {
        throw new InvalidGroupLinkException("No reference was in the uri");
      }

      byte[] bytes;
      try {
        bytes = Base64.decode(encoding);
      } catch (IllegalArgumentException e) {
        throw new InvalidGroupLinkException(e);
      }

      GroupInviteLink groupInviteLink = GroupInviteLink.ADAPTER.decode(bytes);

      //noinspection SwitchStatementWithTooFewBranches
      if (groupInviteLink.contentsV1 != null) {
        GroupInviteLink.GroupInviteLinkContentsV1 groupInviteLinkContentsV1 = groupInviteLink.contentsV1;
        GroupMasterKey                            groupMasterKey            = new GroupMasterKey(groupInviteLinkContentsV1.groupMasterKey.toByteArray());
        GroupLinkPassword                         password                  = GroupLinkPassword.fromBytes(groupInviteLinkContentsV1.inviteLinkPassword.toByteArray());

        return new GroupInviteLinkUrl(groupMasterKey, password);
      } else {
        throw new UnknownGroupLinkVersionException("Url contains no known group link content");
      }
    } catch (InvalidInputException | IllegalStateException | IOException e) {
      throw new InvalidGroupLinkException(e);
    }
  }

  /**
   * @return {@link URI} if the host name matches a Picchat group link.
   */
  private static URI getGroupUrl(@NonNull String urlString) {
    try {
      URI url = new URI(urlString);

      if (!"https".equalsIgnoreCase(url.getScheme()) &&
          !"sgnl".equalsIgnoreCase(url.getScheme()))
      {
        return null;
      }

      String host = url.getHost();

      boolean isPicchatLink = GROUP_URL_HOST.equalsIgnoreCase(host);
      boolean isLegacyLink  = GROUP_URL_FALLBACK.equalsIgnoreCase(host);
      boolean isPagesLink   = PAGES_URL_HOST.equalsIgnoreCase(host) &&
                              url.getPath() != null &&
                              url.getPath().startsWith(PAGES_URL_PATH);

      return (isPicchatLink || isLegacyLink || isPagesLink) ? url : null;

    } catch (URISyntaxException e) {
      return null;
    }
  }

  private GroupInviteLinkUrl(@NonNull GroupMasterKey groupMasterKey, @NonNull GroupLinkPassword password) {
    this.groupMasterKey = groupMasterKey;
    this.password       = password;
    this.url            = createUrl(groupMasterKey, password);
  }

  protected static @NonNull String createUrl(@NonNull GroupMasterKey groupMasterKey, @NonNull GroupLinkPassword password) {
    GroupInviteLink groupInviteLink = new GroupInviteLink.Builder()
                                                         .contentsV1(new GroupInviteLink.GroupInviteLinkContentsV1.Builder()
                                                                                                                  .groupMasterKey(ByteString.of(groupMasterKey.serialize()))
                                                                                                                  .inviteLinkPassword(ByteString.of(password.serialize()))
                                                                                                                  .build())
                                                         .build();

    String encoding = Base64.encodeUrlSafeWithoutPadding(groupInviteLink.encode());

    return GROUP_URL_PREFIX + encoding;
  }

  public @NonNull String getUrl() {
    return url;
  }

  public @NonNull GroupMasterKey getGroupMasterKey() {
    return groupMasterKey;
  }

  public @NonNull GroupLinkPassword getPassword() {
    return password;
  }

  public final static class InvalidGroupLinkException extends Exception {
    public InvalidGroupLinkException(String message) {
      super(message);
    }

    public InvalidGroupLinkException(Throwable cause) {
      super(cause);
    }
  }

  public final static class UnknownGroupLinkVersionException extends Exception {
    public UnknownGroupLinkVersionException(String message) {
      super(message);
    }
  }
}
