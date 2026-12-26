/*
* AllBinary Open License Version 1
* Copyright (c) 2011 AllBinary
* 
* By agreeing to this license you and any business entity you represent are
* legally bound to the AllBinary Open License Version 1 legal agreement.
* 
* You may obtain the AllBinary Open License Version 1 legal agreement from
* AllBinary or the root directory of AllBinary's AllBinary Platform repository.
* 
* Created By: Travis Berthelot
* 
*/
package org.allbinary.business.user.role;

import org.allbinary.util.BasicArrayList;
import org.allbinary.util.BasicArrayListD;

import org.allbinary.business.user.UserFactoryInterface;
import org.allbinary.logic.StdUtil;
import org.allbinary.logic.string.StringValidationUtil;
import org.allbinary.thread.SynchObject;

/**
 *
 * @author user
 */
public class UserRoleB extends UserRole
{
    private static final SynchObject CLASS_LOCK_OBJECT = new SynchObject();

    public static BasicArrayList roleVector = new BasicArrayListD();

    protected UserRoleB(
        BasicUserRole aBasicUserRole,
        UserFactoryInterface aUserFactoryInterface)
   {
        super(aBasicUserRole, aUserFactoryInterface);

        UserRoleB.roleVector.add(this);
   }

   public static UserRole getRole(String role) throws Exception
   {
      synchronized (UserRoleB.CLASS_LOCK_OBJECT) {
      UserRoleFactory.getInstance();
      if(!StringValidationUtil.getInstance().isEmpty(role))
      {
         final BasicArrayList roleVector = UserRoleB.getAll();
         final int size = roleVector.size();
         for(int index = 0; index < size; index++)
         {
            UserRole userRole = (UserRole) roleVector.get(index);

            if(role.compareTo(userRole.toString()) == 0)
            {
               return userRole;
            }
         }
      }
      throw new Exception("Unable to get role - Unknown Role = " + role);
      }
   }

   public static BasicArrayList getAll()
   {
      UserRoleFactory.getInstance();
      return UserRoleB.roleVector;
   }

}
